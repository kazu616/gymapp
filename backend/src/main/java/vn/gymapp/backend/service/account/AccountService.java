package vn.gymapp.backend.service.account;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.CatalogValidationUtil.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.dto.account.CreateAccountCommand;

@Service
public class AccountService {
    private final AccessService access;
    private final CatalogDataService catalog;
    private final CatalogAccessService catalogAccess;

    public AccountService(
            AccessService access,
            CatalogDataService catalog,
            CatalogAccessService catalogAccess) {
        this.access = access;
        this.catalog = catalog;
        this.catalogAccess = catalogAccess;
    }

    public void validateStaff(Object key, Map<String, Object> form, Map<String, Object> merged,
                       Map<String, Object> changes) {
        requiredFields(merged,"full_name","role");
        if(!Set.of(StaffRole.BRANCH_ADMIN.name(),StaffRole.PT.name(),StaffRole.ATTENDANT.name()).contains(merged.get("role"))) throw Problem.invalid("Chức vụ không hợp lệ.");
        String password=text(form,"password");
        if(password!=null) changes.put("password_hash",access.hash(password));
        if (merged.get("username")!=null && key==null && password==null) throw Problem.invalid("Nhập mật khẩu cho tài khoản mới.");
        if(changes.containsKey("username") && changes.get("username")==null) changes.put("password_hash",null);
        if(password!=null && merged.get("username")==null) throw Problem.invalid("Nhập tên đăng nhập trước khi đặt mật khẩu.");
    }

    @Transactional
    public long createManager(SessionUser user,long branch,CreateAccountCommand form) {
        if(user.tenantAdmin())access.ownsBranch(user,branch);else access.platform(user);
        catalog.lockBranch(branch);
        catalogAccess.find(BRANCH,null,branch);
        return (long)catalog.create(STAFF,branch,Map.of("full_name",required(form.fullName(), "full_name"),"role",StaffRole.BRANCH_ADMIN.name(),
                "username",required(form.username(), "username"),"password_hash",access.hash(required(form.password(), "password"))));
    }

    @Transactional
    public long createOwner(SessionUser user,long tenant,CreateAccountCommand form) {
        access.platform(user);
        catalogAccess.find(TENANT,null,tenant);
        return (long)catalog.create(STAFF,null,Map.of("tenant_id",tenant,"full_name",required(form.fullName(), "full_name"),
                "role",StaffRole.TENANT_ADMIN.name(),"username",required(form.username(), "username"),"password_hash",access.hash(required(form.password(), "password"))));
    }
}
