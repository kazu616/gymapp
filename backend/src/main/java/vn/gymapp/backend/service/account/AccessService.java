package vn.gymapp.backend.service.account;

import java.nio.charset.StandardCharsets;
import java.time.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.ErrorCode;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.branch.TenantQueryService;
import vn.gymapp.backend.service.dto.account.AccountData;
import vn.gymapp.backend.service.license.LicenseService;
import vn.gymapp.backend.service.mapper.AccountMapper;
import vn.gymapp.backend.util.InputUtil;

@Service
public class AccessService {
    private final StaffQueryService staffQueries;
    private final TenantQueryService tenantQueries;
    private final LicenseService licenses;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    private final String dummyHash=encoder.encode("not-an-account");
    private final ZoneId zone;
    private final byte[] hmacKey;

    public AccessService(
            StaffQueryService staffQueries,
            TenantQueryService tenantQueries,
            LicenseService licenses,
            @Value("${GYM_TIME_ZONE}") String zoneId,
            @Value("${GYM_PHONE_HMAC_KEY}") String key) {
        this.staffQueries = staffQueries;
        this.tenantQueries = tenantQueries;
        this.licenses = licenses;
        zone=ZoneId.of(zoneId);
        hmacKey=key.getBytes(StandardCharsets.UTF_8);
        if(hmacKey.length<32) throw new IllegalArgumentException("GYM_PHONE_HMAC_KEY requires at least 32 bytes");
    }

    public SessionUser login(String username, String password) {
        if (password==null || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new Problem(401,ErrorCode.LOGIN_FAILED,"Sai tên đăng nhập hoặc mật khẩu.");
        AccountData account = staffQueries.account(username);
        String passwordHash = account == null ? dummyHash : account.passwordHash();
        if (!encoder.matches(password, passwordHash) || account == null) {
            throw new Problem(401, ErrorCode.LOGIN_FAILED, "Sai tên đăng nhập hoặc mật khẩu.");
        }
        return AccountMapper.toSessionUser(account);
    }

    public SessionUser current(Long id) {
        return current(id, null);
    }

    public SessionUser current(Long id, Long selectedBranch) {
        AccountData account = id == null ? null : staffQueries.account(id);
        if (account == null) {
            throw new Problem(401, ErrorCode.SESSION_REQUIRED, "Vui lòng đăng nhập.");
        }
        SessionUser user = AccountMapper.toSessionUser(account);
        if (user.tenantAdmin()) {
            return selectBranch(user, selectedBranch);
        }
        return user;
    }


    public long branch(SessionUser user) {
        if(user.tenantAdmin()) {
            tenant(user);
            if(user.branchId()==null)throw Problem.invalid("Chọn một chi nhánh để thực hiện thao tác.");
            ownsBranch(user,user.branchId());
        }
        if (user.platform() || user.branchId()==null) throw Problem.forbidden();
        licenses.requireActive(user.branchId(),now());
        return user.branchId();
    }

    public void platform(SessionUser user) { if (!user.platform()) throw Problem.forbidden(); }

    public long tenant(SessionUser user) {
        if(!user.tenantAdmin() || user.tenantId()==null)throw Problem.forbidden();
        if(!tenantQueries.activeTenant(user.tenantId()))throw Problem.forbidden();
        return user.tenantId();
    }

    public void ownsBranch(SessionUser user,long branch) {
        if(!tenantQueries.branchBelongs(branch,tenant(user)))throw Problem.missing("Không tìm thấy chi nhánh trong đại lý.");
    }

    public SessionUser selectBranch(SessionUser user,Long branch) {
        tenant(user);
        if(branch!=null)ownsBranch(user,branch);
        return new SessionUser(user.id(),branch,user.tenantId(),user.name(),user.role());
    }

    public void manage(SessionUser user) { if(!user.manager()) throw Problem.forbidden(); }

    public void sell(SessionUser user) {
        if(!user.manager() && user.role() != StaffRole.ATTENDANT) throw Problem.forbidden();
    }

    public String hash(String password) {
        return hash(password,8);
    }

    public String hashDemo(String password) { return hash(password,5); }

    private String hash(String password,int minimumLength) {
        if(password==null || password.length()<minimumLength || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw Problem.invalid("Mật khẩu phải có ít nhất "+minimumLength+" ký tự và tối đa 72 byte.");
        return encoder.encode(password);
    }

    public LocalDateTime now() { return InputUtil.atMillis(LocalDateTime.now(zone)); }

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
