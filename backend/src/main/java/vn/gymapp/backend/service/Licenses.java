package vn.gymapp.backend.service;

import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import java.time.LocalDateTime;
import java.util.*;
import javax0.license3j.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import vn.gymapp.backend.data.Catalog;
import vn.gymapp.backend.data.Operations;
import static vn.gymapp.backend.data.Catalog.Resource.*;

@Service
public class Licenses {
    private final Catalog catalog;
    private final Operations operations;
    private final KeyPair keyPair;

    public Licenses(Catalog catalog, Operations operations, @Value("${GYM_LICENSE_PRIVATE_KEY:}") String privateKey,
                    @Value("${GYM_LICENSE_PUBLIC_KEY:}") String publicKey, @Value("${GYM_DEMO_ENABLED:false}") boolean demo,
                    @Value("${GYM_DEMO_KEY_DIRECTORY:}") String demoPath) throws Exception {
        this.catalog=catalog;
        this.operations=operations;
        if (privateKey.isBlank() && publicKey.isBlank() && demo) {
            Path directory=Files.createDirectories(Path.of(demoPath));
            Path file=directory.resolve("license-keypair");
            if (!Files.exists(file)) {
                var generator=KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                var generated=generator.generateKeyPair();
                var base64=Base64.getEncoder();
                Files.writeString(file,base64.encodeToString(generated.getPrivate().getEncoded())+"\n"+
                    base64.encodeToString(generated.getPublic().getEncoded())+"\n", StandardOpenOption.CREATE_NEW);
                try {
                    Files.setPosixFilePermissions(file,java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
                } catch (UnsupportedOperationException ignored) {}
            }
            var keys=Files.readAllLines(file);
            privateKey=keys.get(0);
            publicKey=keys.get(1);
        }
        if (privateKey.isBlank() || publicKey.isBlank()) throw new IllegalArgumentException("Cần đặt cả hai biến khóa License3j.");
        var decoder=Base64.getDecoder();
        var factory=KeyFactory.getInstance("RSA");
        keyPair=new KeyPair(factory.generatePublic(new X509EncodedKeySpec(decoder.decode(publicKey))),
                factory.generatePrivate(new PKCS8EncodedKeySpec(decoder.decode(privateKey))));
        if (!sign("check=ok\n").isOK(keyPair.getPublic())) throw new IllegalArgumentException("Hai khóa license không khớp.");
    }

    private License sign(String features) {
        try {
            var license=License.Create.from(features);
            license.sign(keyPair.getPrivate(),"SHA-512");
            return license;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không ký được license",e);
        }
    }

    public void requireActive(long branch, LocalDateTime now) {
        boolean revoked=false;
        for (var row:operations.activeLicenses(branch,now)) {
            if (row.get("revoked_at")!=null) {
                revoked=true;
                continue;
            }
            if (valid(row)) return;
        }
        if (revoked) throw new Problem(403,"LICENSE_REVOKED","License chi nhánh đã bị thu hồi.");
        throw new Problem(403,"LICENSE_REQUIRED","Chi nhánh cần license đang hiệu lực.");
    }

    private boolean valid(Map<String,Object> row) {
        if (!(row.get("signed_payload") instanceof byte[] payload)) return false;
        try {
            var license=License.Create.from(payload);
            return license.isOK(keyPair.getPublic())
                    && license.get("id").getString().equals(row.get("license_uuid"))
                    && license.get("tenant").getString().equals(row.get("tenant_id").toString())
                    && license.get("branch").getString().equals(row.get("branch_id").toString())
                    && license.get("starts").getString().equals(Inputs.datetime(row.get("starts_at")).toString())
                    && license.get("ends").getString().equals(Inputs.datetime(row.get("expires_at")).toString());
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public long issue(long branch, LocalDateTime now, Map<String,Object> form) {
        catalog.lockBranch(branch);
        var branchRow=catalog.find(BRANCH,null,branch);
        if (branchRow==null) throw Problem.missing("Không tìm thấy chi nhánh.");
        var starts=form.get("starts_at")==null?now:Inputs.atMillis(Inputs.datetime(form.get("starts_at")));
        var ends=Inputs.atMillis(Inputs.datetime(Inputs.required(form,"expires_at")));
        if (!ends.isAfter(starts) || !ends.isAfter(now)) throw Problem.invalid("Thời hạn license không hợp lệ.");
        if (operations.licenseOverlap(branch,starts,ends)) throw Problem.conflict("Chi nhánh đã có license trùng thời gian.");
        String id=UUID.randomUUID().toString();
        byte[] payload=sign("id="+id+"\ntenant="+branchRow.get("tenant_id")+"\nbranch="+branch+
            "\nstarts="+starts+"\nends="+ends+"\n").serialized();
        return (long) catalog.create(LICENSE,branch,Map.of(
                "license_uuid",id,"starts_at",starts,"expires_at",ends,"issued_at",now,"paid_at",now,
                "payment_method",Inputs.required(form,"payment_method"),"amount_vnd",Inputs.amount(form,"amount_vnd"),
                "signed_payload",payload));
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void revoke(long id,LocalDateTime now,String note) {
        var row=catalog.find(LICENSE,null,id);
        if(row==null) throw Problem.missing("Không tìm thấy license.");
        long branch=Inputs.number(row,"branch_id");
        catalog.lockBranch(branch);
        row=catalog.find(LICENSE,branch,id);
        if(row.get("revoked_at")!=null) return;
        var changes=new LinkedHashMap<String,Object>();
        changes.put("revoked_at",now);
        changes.put("revocation_note",note);
        catalog.update(LICENSE,branch,id,changes);
    }
}
