package vn.gymapp.backend.data;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class Catalog {
    public enum Resource {
        TENANT("tenant", "code legal_name tax_code billing_address representative_name representative_phone representative_email is_active"),
        BRANCH("branch", "tenant_id code name address opened_on opens_at closes_at bank_name bank_account_no bank_account_holder payment_methods is_active"),
        MEMBER("member", "coach_staff_id full_name date_of_birth gender phone_e164 email address note is_active"),
        STAFF("staff_account", "full_name date_of_birth gender phone email address role monthly_salary_vnd hired_on shift_starts_at shift_ends_at username is_active"),
        SERVICE("service", "code name description is_active"),
        PLAN("plan", "code name kind duration_value duration_unit access_windows list_price_vnd description is_active"),
        EQUIPMENT("equipment", "asset_code name model_name status unit_price_vnd purchased_on note"),
        REPAIR("equipment_repair", "equipment_id started_at finished_at cost_vnd note"),
        COST("branch_month_cost", "period_month electricity_kwh electricity_rate_vnd water_m3 water_rate_vnd payroll_vnd other_operating_vnd note"),
        MEMBERSHIP("membership", "member_id plan_id renewed_from_id starts_at ends_at paid_at paid_amount_vnd payment_method voided_at void_reason upgraded_from_id credit_amount_vnd superseded_at"),
        DAY_PASS("day_pass", "plan_id nfc_uid visit_on paid_at paid_amount_vnd payment_method voided_at void_reason"),
        ATTENDANCE("attendance", "membership_id day_pass_id staff_id nfc_uid checked_in_at checked_out_at"),
        LICENSE("license_sale", "license_uuid starts_at expires_at amount_vnd payment_method paid_at issued_at revoked_at revocation_note");

        public final String table;
        public final List<String> fields;

        Resource(String table, String fields) {
            this.table = table;
            this.fields = List.of(fields.split(" "));
        }

        public boolean scoped() { return this != TENANT && this != BRANCH; }
        public String key() { return this == COST ? "period_month" : "id"; }

        private String projection() {
            var result = new LinkedHashSet<String>();
            result.add(key());
            if (scoped()) result.add("branch_id");
            result.addAll(fields);
            return String.join(",", result);
        }
    }

    private final EntityAccess entities;
    public Catalog(EntityAccess entities){this.entities=entities;}

    @org.springframework.transaction.annotation.Transactional(readOnly=true)
    public List<Map<String,Object>> rows(Resource resource,Long branch){
        Class<?> type=EntityAccess.TYPES.get(resource.table);
        String scope=branch==null?"":" where e."+(resource==Resource.BRANCH?"id":"branchId")+"=?1";
        var values=branch==null?entities.query(type,"from "+type.getSimpleName()+" e"):
                entities.query(type,"from "+type.getSimpleName()+" e"+scope,branch);
        var counts=new HashMap<Long,Long>();
        if(resource==Resource.STAFF)for(var member:entities.query(vn.gymapp.backend.data.entity.Member.class,"from Member m where m.branchId=?1 and m.isActive=true",branch))
            if(member.coachStaffId!=null)counts.merge(member.coachStaffId,1L,Long::sum);
        var rows=new ArrayList<Map<String,Object>>();
        for(var value:values){
            var row=project(resource,entities.row(value));
            if(resource==Resource.STAFF)row.put("managed_members",counts.getOrDefault(((Number)row.get("id")).longValue(),0L));
            rows.add(row);
        }
        return rows;
    }
    @org.springframework.transaction.annotation.Transactional(readOnly=true)
    public List<Map<String,Object>> tenantRows(Resource resource,long tenant){
        String predicate=switch(resource){case TENANT->"e.id";case BRANCH->"e.tenantId";case LICENSE->"e.branch.tenantId";default->throw new IllegalArgumentException("Phạm vi đại lý không hợp lệ.");};
        var type=EntityAccess.TYPES.get(resource.table);
        return entities.query(type,"from "+type.getSimpleName()+" e where "+predicate+"=?1",tenant).stream().map(e->project(resource,entities.row(e))).toList();
    }
    private Map<String,Object> project(Resource resource,Map<String,Object> original){
        if(original==null)return null;var row=new LinkedHashMap<String,Object>();
        for(String key:resource.projection().split(","))row.put(key,original.get(key));
        return row;
    }
    private Object entity(Resource resource,Long branch,Object key){
        Object id=resource==Resource.COST?new vn.gymapp.backend.data.entity.BranchMonthCostId(branch,
                key instanceof java.time.LocalDate date?date:java.time.LocalDate.parse(key.toString())):Long.valueOf(key.toString());
        Object entity=entities.fresh(EntityAccess.TYPES.get(resource.table),id);
        if(entity!=null&&resource.scoped()&&branch!=null&&!Objects.equals(entities.row(entity).get("branch_id"),branch))return null;
        return entity;
    }
    public Map<String,Object> find(Resource resource,Long branch,Object key){return project(resource,entities.row(entity(resource,branch,key)));}
    public Object create(Resource resource,Long branch,Map<String,Object> data){
        var values=new LinkedHashMap<>(data);if(branch!=null&&resource.scoped())values.put("branch_id",branch);
        return entities.create(resource.table,values);
    }
    public void update(Resource resource,Long branch,Object key,Map<String,Object> data){entities.update(entity(resource,branch,key),data);}
    public void remove(Resource resource,Long branch,Object key){entities.remove(entity(resource,branch,key));}
    public List<Map<String,Object>> services(long branch,long plan){
        return entities.query(vn.gymapp.backend.data.entity.PlanService.class,
                "from PlanService p where p.branchId=?1 and p.planId=?2 order by p.serviceId",branch,plan).stream()
                .map(link->Rows.of("service_id",link.serviceId)).toList();
    }
    public void replaceServices(long branch,long plan,List<Long> ids){
        var old=entities.query(vn.gymapp.backend.data.entity.PlanService.class,"from PlanService p where p.branchId=?1 and p.planId=?2",branch,plan);
        old.stream().filter(link->!ids.contains(link.serviceId)).forEach(entities::remove);
        var existing=old.stream().map(link->link.serviceId).collect(java.util.stream.Collectors.toSet());
        for(long id:ids)if(!existing.contains(id))entities.create("plan_service",Map.of("branch_id",branch,"plan_id",plan,"service_id",id));
    }
    public void lockBranch(long branch){entities.lockBranch(branch);}
}
