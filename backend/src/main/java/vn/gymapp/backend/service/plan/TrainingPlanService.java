package vn.gymapp.backend.service.plan;

import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.CatalogValidationUtil.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.AccessWindow;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.membership.MemberService;
import vn.gymapp.backend.util.InputUtil;

@Service
public class TrainingPlanService {
    private final CatalogDataService catalog;
    private final CatalogAccessService catalogAccess;
    private final PlanUsageService planUsage;
    private final AccessService access;
    private final MemberService members;

    TrainingPlanService(
            CatalogDataService catalog,
            CatalogAccessService catalogAccess,
            PlanUsageService planUsage,
            AccessService access,
            MemberService members) {
        this.catalog = catalog;
        this.catalogAccess = catalogAccess;
        this.planUsage = planUsage;
        this.access = access;
        this.members = members;
    }

    public void validateService(long branch, Object key, Map<String, Object> merged, Map<String, Object> changes) {
        requiredFields(merged,"code","name");
        if(key!=null && Boolean.FALSE.equals(changes.get("is_active"))
                && planUsage.serviceInActivePlan(branch,Long.parseLong(key.toString())))
            throw Problem.conflict("Dịch vụ còn nằm trong gói đang hoạt động.");
    }

    public List<Long> validatePlan(long branch, Object key, Map<String, Object> form,
                            Map<String, Object> previous, Map<String, Object> merged, Map<String, Object> changes) {
        List<Long> serviceIds = null;
        requiredFields(merged,"code","name","kind","duration_value","duration_unit","access_windows","list_price_vnd");
        options(required(merged,"access_windows"),Set.of(AccessWindow.AM.name(),AccessWindow.PM.name(),AccessWindow.ALL_DAY.name()),true);
        amount(merged,"list_price_vnd");
        if(key==null || form.containsKey("service_ids")) {
            String ids=InputUtil.required(form, "service_ids");
            serviceIds=Arrays.stream(ids.split(",")).map(String::trim).map(Long::valueOf).distinct().sorted().toList();
            if(serviceIds.isEmpty()) throw Problem.invalid("Chọn ít nhất một dịch vụ.");
            if (key!=null) {
                List<Long> oldIds = catalog.services(branch,Long.parseLong(key.toString())).stream().map(row->number(row,"service_id")).toList();
                if(oldIds.equals(serviceIds)) serviceIds=null;
            }
            if(serviceIds!=null) for(long service:serviceIds)
                if(!active(catalogAccess.find(SERVICE,branch,service).get("is_active"))) throw Problem.invalid("Dịch vụ đã ngừng hoạt động.");
        }
        if(key!=null) {
            long plan=Long.parseLong(key.toString());
            boolean eligibilityChanged=List.of("kind","duration_value","duration_unit","access_windows").stream()
                .anyMatch(f->changes.containsKey(f) && !Objects.equals(String.valueOf(changes.get(f)),String.valueOf(previous.get(f))));
            if((eligibilityChanged || serviceIds!=null) && planUsage.planUsed(branch,plan,access.now()))
                throw Problem.conflict("Gói đã có lịch sử mua. Hãy tạo phiên bản gói mới để đổi thời hạn, dịch vụ hoặc khung giờ.");
            if(Boolean.FALSE.equals(changes.get("is_active")) && active(previous.get("is_active"))) stopGuard(branch,plan,previous);
        }
        return serviceIds;
    }

    public void remove(long branch, Object key, Map<String, Object> row) {
        stopGuard(branch,Long.parseLong(key.toString()),row);
        if(planUsage.planUsed(branch,Long.parseLong(key.toString()),access.now())) {
            catalog.update(PLAN,branch,key,Map.of("is_active",false));
            return;
        }
        catalog.replaceServices(branch,Long.parseLong(key.toString()),List.of());
        catalog.remove(PLAN, branch, key);
    }

    private void stopGuard(long branch,long plan,Map<String,Object> current) {
        LocalDateTime now = access.now();
        Map<String, Object> shop = catalogAccess.find(BRANCH,null,branch);
        LocalTime closes=time(shop.get("closes_at"));
        String windows=current.get("access_windows").toString();
        LocalTime last=windows.equals(AccessWindow.AM.name())?LocalTime.of(7,0):windows.contains(AccessWindow.PM.name())?LocalTime.of(21,0):closes;
        if(closes.isBefore(last)) last=closes;
        if(members.membershipLookup(branch,now).holdsPlan(plan)
                || planUsage.planHasPendingUsage(branch,plan,now,now.toLocalTime().isBefore(last)))
            throw Problem.conflict("Gói còn hội viên sử dụng, chờ hiệu lực, còn hạn gia hạn hoặc có bill/lượt đang mở.");
    }
}
