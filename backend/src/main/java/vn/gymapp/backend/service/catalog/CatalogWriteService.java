package vn.gymapp.backend.service.catalog;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.account.AccountService;
import vn.gymapp.backend.service.branch.BranchCostService;
import vn.gymapp.backend.service.branch.BranchValidationService;
import vn.gymapp.backend.service.equipment.EquipmentService;
import vn.gymapp.backend.service.membership.MemberService;
import vn.gymapp.backend.service.plan.PlanUsageService;
import vn.gymapp.backend.service.plan.TrainingPlanService;

@Service
public class CatalogWriteService {
    private final CatalogAccessService catalogAccess;
    private final CatalogDataService catalog;
    private final PlanUsageService planUsage;
    private final AccessService access;
    private final MemberService members;
    private final AccountService accounts;
    private final BranchValidationService branches;
    private final BranchCostService costs;
    private final TrainingPlanService plans;
    private final EquipmentService equipment;

    public CatalogWriteService(
            CatalogAccessService catalogAccess,
            CatalogDataService catalog,
            PlanUsageService planUsage,
            AccessService access,
            MemberService members,
            AccountService accounts,
            BranchValidationService branches,
            BranchCostService costs,
            TrainingPlanService plans,
            EquipmentService equipment) {
        this.catalogAccess = catalogAccess;
        this.catalog = catalog;
        this.planUsage = planUsage;
        this.access = access;
        this.members = members;
        this.accounts = accounts;
        this.branches = branches;
        this.costs = costs;
        this.plans = plans;
        this.equipment = equipment;
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Object save(SessionUser user,Resource resource,Object key,Map<String,Object> form) {
        if(Set.of(LICENSE,ATTENDANCE,DAY_PASS,MEMBERSHIP).contains(resource)) throw Problem.forbidden();
        Long branch=catalogAccess.lockScope(user,resource);
        if(user.tenantAdmin() && resource==TENANT && key==null)throw Problem.forbidden();
        if(resource==BRANCH && branch!=null && (key==null || id(Map.of("id",key),"id")!=branch)) throw Problem.forbidden();
        if(resource==COST && key!=null && form.get("period_month")!=null && !key.toString().equals(form.get("period_month").toString()))
            throw Problem.invalid("Không thể đổi tháng của một kỳ đã lưu.");

        Map<String,Object> previous=key==null?Map.of():catalogAccess.find(resource,branch,key);
        if(key!=null)catalogAccess.verifyTenantResource(user,resource,previous);
        LinkedHashMap<String, Object> changes = new LinkedHashMap<String,Object>();
        for(String field:resource.fields) {
            if(form.containsKey(field)) {
                Object value = form.get(field);
                changes.put(field, value instanceof String input ? catalogText(field, input) : value);
            }
        }
        if(resource==BRANCH && branch!=null) changes.keySet().removeAll(Set.of("tenant_id","is_active"));
        if(user.tenantAdmin() && resource==BRANCH) {
            if(form.get("tenant_id")!=null && id(form, "tenant_id")!=access.tenant(user))throw Problem.forbidden();
            changes.put("tenant_id",access.tenant(user));
        }
        if(user.tenantAdmin() && resource==TENANT)changes.keySet().removeAll(Set.of("code","is_active"));
        if (changes.isEmpty() && key==null) throw Problem.invalid("Cần nhập dữ liệu.");
        if (resource == COST && key == null) costs.prepareNewCost(branch, changes);
        LinkedHashMap<String, Object> merged = new LinkedHashMap<>(previous);
        merged.putAll(changes);

        List<Long> serviceIds = null;
        switch (resource) {
            case TENANT -> branches.validateTenant(merged);
            case BRANCH -> branches.validateBranch(merged, changes);
            case MEMBER -> members.validate(branch, merged, changes);
            case STAFF -> accounts.validateStaff(key, form, merged, changes);
            case SERVICE -> plans.validateService(branch, key, merged, changes);
            case PLAN -> serviceIds = plans.validatePlan(branch, key, form, previous, merged, changes);
            case EQUIPMENT -> equipment.validateEquipment(merged);
            case REPAIR -> equipment.validateRepair(branch, key, previous, merged);
            case COST -> branches.validateCost(merged);
            default -> throw Problem.forbidden();
        }

        Object result=key;
        if(key==null) result=catalog.create(resource,branch,changes);
        else catalog.update(resource,branch,key,changes);
        if(serviceIds!=null) catalog.replaceServices(branch,Long.parseLong(result.toString()),serviceIds);
        if (resource == REPAIR) equipment.updateStatus(branch, merged);
        return result;
    }


    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void remove(SessionUser user,Resource resource,Object key) {
        if(Set.of(LICENSE,ATTENDANCE,DAY_PASS,MEMBERSHIP,REPAIR).contains(resource)) throw Problem.forbidden();
        Long branch=catalogAccess.lockScope(user,resource);
        if(user.tenantAdmin() && resource==TENANT)throw Problem.forbidden();
        if(resource==BRANCH && branch!=null) throw Problem.forbidden();
        Map<String, Object> row = catalogAccess.find(resource,branch,key);
        catalogAccess.verifyTenantResource(user,resource,row);
        if (resource == PLAN) {
            plans.remove(branch, key, row);
            return;
        }
        if(Set.of(MEMBER,STAFF,SERVICE,TENANT,BRANCH).contains(resource)) {
            if(resource==SERVICE && planUsage.serviceInActivePlan(branch,Long.parseLong(key.toString())))
                throw Problem.conflict("Dịch vụ còn nằm trong gói đang hoạt động.");
            catalog.update(resource,branch,key,Map.of("is_active",false));
            return;
        }
        catalog.remove(resource,branch,key);
    }
}
