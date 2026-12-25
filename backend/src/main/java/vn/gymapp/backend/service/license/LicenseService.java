package vn.gymapp.backend.service.license;

import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.List;
import javax0.license3j.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.ErrorCode;
import vn.gymapp.backend.model.enums.LicenseStatus;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.dto.license.IssueLicenseCommand;
import vn.gymapp.backend.service.dto.license.LicenseData;
import vn.gymapp.backend.util.InputUtil;

@Service
public class LicenseService {
    private final CatalogDataService catalog;
    private final LicenseQueryService licenseQueries;
    private final KeyPair keyPair;

    public LicenseService(
            CatalogDataService catalog,
            LicenseQueryService licenseQueries,
            @Value("${GYM_LICENSE_PRIVATE_KEY:}") String privateKey,
            @Value("${GYM_LICENSE_PUBLIC_KEY:}") String publicKey,
            @Value("${GYM_DEMO_ENABLED:false}") boolean demo,
            @Value("${GYM_DEMO_KEY_DIRECTORY:}") String demoPath) throws Exception {
        this.catalog=catalog;
        this.licenseQueries = licenseQueries;
        if (privateKey.isBlank() && publicKey.isBlank() && demo) {
            Path directory=Files.createDirectories(Path.of(demoPath));
            Path file=directory.resolve("license-keypair");
            if (!Files.exists(file)) {
                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                KeyPair generated = generator.generateKeyPair();
                Encoder base64 = Base64.getEncoder();
                Files.writeString(file,base64.encodeToString(generated.getPrivate().getEncoded())+"\n"+
                    base64.encodeToString(generated.getPublic().getEncoded())+"\n", StandardOpenOption.CREATE_NEW);
                try {
                    Files.setPosixFilePermissions(file,java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
                } catch (UnsupportedOperationException ignored) {}
            }
            List<String> keys = Files.readAllLines(file);
            privateKey=keys.get(0);
            publicKey=keys.get(1);
        }
        if (privateKey.isBlank() || publicKey.isBlank()) throw new IllegalArgumentException("Cần đặt cả hai biến khóa License3j.");
        Decoder decoder = Base64.getDecoder();
        KeyFactory factory = KeyFactory.getInstance("RSA");
        keyPair=new KeyPair(factory.generatePublic(new X509EncodedKeySpec(decoder.decode(publicKey))),
                factory.generatePrivate(new PKCS8EncodedKeySpec(decoder.decode(privateKey))));
        if (!sign("check=ok\n").isOK(keyPair.getPublic())) throw new IllegalArgumentException("Hai khóa license không khớp.");
    }

    private License sign(String features) {
        try {
            License license = License.Create.from(features);
            license.sign(keyPair.getPrivate(),"SHA-512");
            return license;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không ký được license",e);
        }
    }

    public void requireActive(long branch, LocalDateTime now) {
        boolean revoked=false;
        for (LicenseData row : licenseQueries.activeLicenses(branch,now)) {
            if (row.revokedAt()!=null) {
                revoked=true;
                continue;
            }
            if (valid(row)) return;
        }
        if (revoked) throw new Problem(403,ErrorCode.LICENSE_REVOKED,"License chi nhánh đã bị thu hồi.");
        throw new Problem(403,ErrorCode.LICENSE_REQUIRED,"Chi nhánh cần license đang hiệu lực.");
    }

    private boolean valid(LicenseData row) {
        byte[] payload = row.signedPayload();
        if (payload == null) return false;
        try {
            License license = License.Create.from(payload);
            return license.isOK(keyPair.getPublic())
                    && license.get("id").getString().equals(row.licenseUuid())
                    && license.get("tenant").getString().equals(row.tenantId().toString())
                    && license.get("branch").getString().equals(row.branchId().toString())
                    && license.get("starts").getString().equals(row.startsAt().toString())
                    && license.get("ends").getString().equals(row.expiresAt().toString());
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public long issue(long branch, LocalDateTime now, IssueLicenseCommand form) {
        catalog.lockBranch(branch);
        Map<String, Object> branchRow = catalog.find(BRANCH,null,branch);
        if (branchRow==null) throw Problem.missing("Không tìm thấy chi nhánh.");
        LocalDateTime starts = form.startsAt()==null?now:InputUtil.atMillis(InputUtil.datetime(form.startsAt()));
        LocalDateTime ends = InputUtil.atMillis(InputUtil.datetime(InputUtil.required(form.expiresAt(), "expires_at")));
        if (!ends.isAfter(starts) || !ends.isAfter(now)) throw Problem.invalid("Thời hạn license không hợp lệ.");
        if (licenseQueries.licenseOverlap(branch,starts,ends)) throw Problem.conflict("Chi nhánh đã có license trùng thời gian.");
        String id=UUID.randomUUID().toString();
        byte[] payload=sign("id="+id+"\ntenant="+branchRow.get("tenant_id")+"\nbranch="+branch+
            "\nstarts="+starts+"\nends="+ends+"\n").serialized();
        return (long) catalog.create(LICENSE,branch,Map.of(
                "license_uuid",id,"starts_at",starts,"expires_at",ends,"issued_at",now,"paid_at",now,
                "payment_method",InputUtil.required(form.paymentMethod(), "payment_method"),"amount_vnd",InputUtil.amount(form.amountVnd(), "amount_vnd"),
                "signed_payload",payload));
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void revoke(long id,LocalDateTime now,String note) {
        InputUtil.validateLength("revocation_note", note);
        Map<String, Object> row = catalog.find(LICENSE,null,id);
        if(row==null) throw Problem.missing("Không tìm thấy license.");
        long branch=InputUtil.number(row,"branch_id");
        catalog.lockBranch(branch);
        row=catalog.find(LICENSE,branch,id);
        LicenseStatus status = LicenseStatus.at((LocalDateTime) row.get("starts_at"),
                (LocalDateTime) row.get("expires_at"), (LocalDateTime) row.get("revoked_at"), now);
        if (status != LicenseStatus.ACTIVE) throw Problem.conflict("Chỉ có thể thu hồi giấy phép đang có hiệu lực.");
        LinkedHashMap<String, Object> changes = new LinkedHashMap<String,Object>();
        changes.put("revoked_at",now);
        changes.put("revocation_note",note);
        catalog.update(LICENSE,branch,id,changes);
    }
}
