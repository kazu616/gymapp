package vn.gymapp.backend.service.catalog;

import java.util.*;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.account.AccessService;

@Service
public class CatalogAccessService {
    private final CatalogDataService catalog;
    private final AccessService access;

    public CatalogAccessService(
            CatalogDataService catalog,
            AccessService access) {
        this.catalog = catalog;
        this.access = access;
    }

    void verifyTenantResource(SessionUser user,Resource resource,Map<String,Object> row) {
        if(!user.tenantAdmin())return;
        if(resource==TENANT && number(row,"id")!=access.tenant(user))throw Problem.missing("Không tìm thấy đại lý.");
        if(resource==BRANCH)access.ownsBranch(user,number(row,"id"));
        if(resource==LICENSE)access.ownsBranch(user,number(row,"branch_id"));
    }

    Long readScope(SessionUser user,Resource resource) {
        if(user.tenantAdmin()) {
            access.tenant(user);
            if(Set.of(TENANT,BRANCH,LICENSE).contains(resource))return null;
        }
        if(user.platform()) {
            if(resource!=TENANT && resource!=BRANCH && resource!=LICENSE) throw Problem.forbidden();
            return null;
        }
        if(user.coach() && !Set.of(MEMBER,PLAN,SERVICE).contains(resource))throw Problem.forbidden();
        if(!user.manager() && resource==ATTENDANCE)throw Problem.forbidden();
        if(resource==LICENSE && user.manager() && user.branchId()!=null) return user.branchId();
        if(resource==TENANT || resource==LICENSE) throw Problem.forbidden();
        if(!user.manager() && Set.of(STAFF,COST,REPAIR,EQUIPMENT).contains(resource)) throw Problem.forbidden();
        return access.branch(user);
    }

    public Map<String, Object> find(Resource resource, Long branch, Object key) {
        Map<String, Object> row = catalog.find(resource, branch, key);
        if (row == null) throw Problem.missing("Không tìm thấy dữ liệu trong phạm vi hiện tại.");
        return row;
    }

    Long lockScope(SessionUser user,Resource resource) {
        Long branch=readScope(user,resource);
        if(branch!=null) {
            if(resource==MEMBER) access.sell(user); else access.manage(user);
            catalog.lockBranch(branch);
            access.branch(user);
        }
        return branch;
    }

    public long lockOperations(SessionUser user,boolean sale) {
        if(sale) access.sell(user);
        if(user.branchId()==null) throw Problem.forbidden();
        catalog.lockBranch(user.branchId());
        return access.branch(user);
    }
}
