package vn.gymapp.backend.service.catalog;

import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.model.enums.LicenseStatus;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.account.StaffQueryService;
import vn.gymapp.backend.service.dto.catalog.CatalogFilter;
import vn.gymapp.backend.service.membership.MemberService;
import vn.gymapp.backend.service.membership.MembershipQueryService;
import vn.gymapp.backend.util.MembershipLookup;
import vn.gymapp.backend.util.RowSearchUtil;

@Service
public class CatalogReadService {
    private final CatalogAccessService catalogAccess;
    private final CatalogDataService catalog;
    private final StaffQueryService staffQueries;
    private final MembershipQueryService membershipQueries;
    private final AccessService access;
    private final MemberService members;

    public CatalogReadService(
            CatalogAccessService catalogAccess,
            CatalogDataService catalog,
            StaffQueryService staffQueries,
            MembershipQueryService membershipQueries,
            AccessService access,
            MemberService members) {
        this.catalogAccess = catalogAccess;
        this.catalog = catalog;
        this.staffQueries = staffQueries;
        this.membershipQueries = membershipQueries;
        this.access = access;
        this.members = members;
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> list(SessionUser user, Resource resource, String keyword, int offset,List<CatalogFilter> filters) {
        Long branch=catalogAccess.readScope(user,resource);
        List<CatalogFilter> validated;
        try { validated=CatalogFilter.validate(resource,filters); }
        catch(IllegalArgumentException e) { throw Problem.invalid(e.getMessage()); }
        LocalDateTime now = access.now();
        MembershipLookup membershipLookup = resource==MEMBER?members.membershipLookup(branch,now):null;
        List<Map<String, Object>> candidates = user.tenantAdmin() && Set.of(TENANT,BRANCH,LICENSE).contains(resource)
                ?catalog.tenantRows(resource,access.tenant(user)):catalog.rows(resource,branch);
        if (resource == REPAIR || resource == DAY_PASS) addReferenceCodes(resource, branch, candidates);
        if(resource==BRANCH)for(Map<String, Object> row:candidates)
            row.put("tenant_name",catalogAccess.find(TENANT,null,number(row,"tenant_id")).get("legal_name"));
        if (resource == LICENSE) {
            Map<Long, Map<String,Object>> branches = new HashMap<>();
            for (Map<String,Object> row : candidates) {
                Map<String,Object> location = branches.computeIfAbsent(number(row,"branch_id"),
                        id -> catalogAccess.find(BRANCH, null, id));
                row.put("branch_name", location.get("name"));
                row.put("tenant_id", location.get("tenant_id"));
                row.put("license_status", LicenseStatus.at((LocalDateTime) row.get("starts_at"),
                        (LocalDateTime) row.get("expires_at"), (LocalDateTime) row.get("revoked_at"), now).name());
            }
        }
        if(user.coach() && resource==MEMBER)candidates=candidates.stream()
                .filter(row->Objects.equals(row.get("coach_staff_id"),user.id())).toList();
        for(Map<String, Object> row:candidates) {
            if (resource == MEMBER) {
                row.remove("cccd");
                if (!user.coach()) row.put("access_code", row.get("id").toString());
            }
            if(membershipLookup!=null)row.putAll(membershipLookup.filterFields(number(row,"id")));
            if(resource==STAFF)row.put("access_code","NV"+row.get("id"));
        }
        List<Map<String, Object>> rows = candidates.stream()
                .filter(row->keyword.isBlank() || RowSearchUtil.normalized(row.values().toString()).contains(RowSearchUtil.normalized(keyword)))
                .filter(row->validated.stream().allMatch(filter->RowSearchUtil.matches(row,filter)))
                .sorted((a,b)->{
                    Object left=a.get(resource.key()),right=b.get(resource.key());
                    return left instanceof Number x&&right instanceof Number y?Long.compare(y.longValue(),x.longValue()):right.toString().compareTo(left.toString());
                }).skip(offset).limit(100).toList();
        if (resource == LICENSE) rows.forEach(row -> row.remove("tenant_id"));
        if(membershipLookup!=null)for(Map<String, Object> row:rows) {
            members.memberPlan(membershipLookup,row,now);
            if(user.coach())members.coachView(row);
        }
        return rows;
    }

    private void addReferenceCodes(Resource resource, long branch, List<Map<String, Object>> rows) {
        if (rows.isEmpty()) return;
        boolean repair = resource == REPAIR;
        Map<Long, Map<String, Object>> references = new HashMap<>();
        for (Map<String, Object> item : catalog.rows(repair ? EQUIPMENT : PLAN, branch)) {
            references.put(number(item, "id"), item);
        }
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = references.get(number(row, repair ? "equipment_id" : "plan_id"));
            if (item == null) continue;
            row.put(repair ? "asset_code" : "plan_code", item.get(repair ? "asset_code" : "code"));
            row.put(repair ? "equipment_name" : "plan_name", item.get("name"));
        }
    }

    @Transactional(readOnly=true)
    public Map<String,Object> get(SessionUser user, Resource resource,Object key) {
        Long branch=catalogAccess.readScope(user,resource);
        if(resource==BRANCH && branch!=null && id(Map.of("id",key),"id")!=branch) throw Problem.forbidden();
        LinkedHashMap<String, Object> row = new LinkedHashMap<>(catalogAccess.find(resource,branch,key));
        catalogAccess.verifyTenantResource(user,resource,row);
        if (resource == REPAIR || resource == DAY_PASS) addReferenceCodes(resource, branch, List.of(row));
        if(user.coach() && resource==MEMBER && !Objects.equals(row.get("coach_staff_id"),user.id()))
            throw Problem.missing("Không tìm thấy học viên trong danh sách phụ trách.");
        if(resource==MEMBER) {
            row.put("access_code",row.get("id").toString());
            row.put("coach_staff_name",row.get("coach_staff_id")==null?null:staffQueries.coachName(branch,number(row,"coach_staff_id")));
            LocalDateTime now = access.now();
            members.memberPlan(members.membershipLookup(branch,now),row,now);
            if(!user.coach())row.put("membership_history",membershipQueries.memberHistory(branch,number(row,"id")));
            if(user.coach()) {
                row.put("plan_services",row.get("plan_id")==null?List.of():planServices(branch,number(row,"plan_id")));
                members.coachView(row);
            }
        }
        if(resource==PLAN) row.put("service_ids",catalog.services(branch,id(row,"id")).stream()
                .map(link->link.get("service_id").toString()).reduce((a,b)->a+","+b).orElse(""));
        if(resource==STAFF) row.put("access_code","NV"+row.get("id"));
        if(resource==PLAN) row.put("services",planServices(branch,Long.parseLong(key.toString())));
        return row;
    }

    private List<Map<String,Object>> planServices(long branch,long plan) {
        return catalog.services(branch,plan).stream().map(link->catalogAccess.find(SERVICE,branch,number(link,"service_id"))).toList();
    }
}
