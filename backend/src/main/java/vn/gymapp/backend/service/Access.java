package vn.gymapp.backend.service;

import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import vn.gymapp.backend.data.Operations;

@Service
public class Access {
    public record User(long id, Long branchId, Long tenantId, String name, String role) {
        public boolean platform() { return role.equals("PLATFORM_ADMIN"); }
        public boolean manager() { return role.equals("BRANCH_ADMIN") || tenantAdmin(); }
        public boolean tenantAdmin() { return role.equals("TENANT_ADMIN"); }
        public boolean coach() { return role.equals("PT"); }
    }

    private final Operations operations;
    private final Licenses licenses;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    private final String dummyHash=encoder.encode("not-an-account");
    private final ZoneId zone;
    private final byte[] hmacKey;

    public Access(Operations operations, Licenses licenses, @Value("${GYM_TIME_ZONE}") String zoneId,
                  @Value("${GYM_PHONE_HMAC_KEY}") String key) {
        this.operations=operations;
        this.licenses=licenses;
        zone=ZoneId.of(zoneId);
        hmacKey=key.getBytes(StandardCharsets.UTF_8);
        if(hmacKey.length<32) throw new IllegalArgumentException("GYM_PHONE_HMAC_KEY requires at least 32 bytes");
    }

    public User login(String username, String password) {
        if (password==null || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new Problem(401,"LOGIN_FAILED","Sai tên đăng nhập hoặc mật khẩu.");
        var row=operations.account(username);
        String digest=row==null?dummyHash:(String)row.get("password_hash");
        if (!encoder.matches(password,digest) || row==null)
            throw new Problem(401,"LOGIN_FAILED","Sai tên đăng nhập hoặc mật khẩu.");
        return user(row);
    }

    public User current(Long id) {
        return current(id,null);
    }

    public User current(Long id,Long selectedBranch) {
        var row=id==null?null:operations.account(id);
        if(row==null) throw new Problem(401,"SESSION_REQUIRED","Vui lòng đăng nhập.");
        var user=user(row);
        return user.tenantAdmin()?selectBranch(user,selectedBranch):user;
    }

    private User user(Map<String,Object> row) {
        Number branch=(Number) row.get("branch_id");
        Number tenant=(Number)row.get("tenant_id");
        return new User(Inputs.number(row,"id"), branch==null?null:branch.longValue(),tenant==null?null:tenant.longValue(),
                        row.get("full_name").toString(),row.get("role").toString());
    }

    public long branch(User user) {
        if(user.tenantAdmin()) {
            tenant(user);
            if(user.branchId()==null)throw Problem.invalid("Chọn một chi nhánh để thực hiện thao tác.");
            ownsBranch(user,user.branchId());
        }
        if (user.platform() || user.branchId()==null) throw Problem.forbidden();
        licenses.requireActive(user.branchId(),now());
        return user.branchId();
    }

    public void platform(User user) { if (!user.platform()) throw Problem.forbidden(); }

    public long tenant(User user) {
        if(!user.tenantAdmin() || user.tenantId()==null)throw Problem.forbidden();
        if(!operations.activeTenant(user.tenantId()))throw Problem.forbidden();
        return user.tenantId();
    }

    public void ownsBranch(User user,long branch) {
        if(!operations.branchBelongs(branch,tenant(user)))throw Problem.missing("Không tìm thấy chi nhánh trong đại lý.");
    }

    public User selectBranch(User user,Long branch) {
        tenant(user);
        if(branch!=null)ownsBranch(user,branch);
        return new User(user.id(),branch,user.tenantId(),user.name(),user.role());
    }

    public void manage(User user) { if(!user.manager()) throw Problem.forbidden(); }

    public void sell(User user) {
        if(!user.manager() && !user.role().equals("ATTENDANT")) throw Problem.forbidden();
    }

    public String hash(String password) {
        return hash(password,8);
    }

    String hashDemo(String password) { return hash(password,5); }

    private String hash(String password,int minimumLength) {
        if(password==null || password.length()<minimumLength || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw Problem.invalid("Mật khẩu phải có ít nhất "+minimumLength+" ký tự và tối đa 72 byte.");
        return encoder.encode(password);
    }

    public LocalDateTime now() { return Inputs.atMillis(LocalDateTime.now(zone)); }

    public byte[] phoneKey(long branch,String phone) {
        if(phone==null) return null;
        try {
            Mac mac=Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacKey,"HmacSHA256"));
            return mac.doFinal((branch+":"+phone).getBytes(StandardCharsets.UTF_8));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
