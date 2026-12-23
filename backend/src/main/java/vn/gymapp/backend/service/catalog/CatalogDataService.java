package vn.gymapp.backend.service.catalog;

import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.mapper.EntityMapper;
import vn.gymapp.backend.util.RowUtil;

@Service
@Transactional
public class CatalogDataService {
    private final EntityRepository entities;
    private final BranchRepository branchRepository;
    private final LicenseSaleRepository licenseSaleRepository;
    private final MemberRepository memberRepository;
    private final PlanServiceRepository planServiceRepository;
    private final TenantRepository tenantRepository;

    public CatalogDataService(
            EntityRepository entities,
            BranchRepository branchRepository,
            LicenseSaleRepository licenseSaleRepository,
            MemberRepository memberRepository,
            PlanServiceRepository planServiceRepository,
            TenantRepository tenantRepository) {
        this.entities = entities;
        this.branchRepository = branchRepository;
        this.licenseSaleRepository = licenseSaleRepository;
        this.memberRepository = memberRepository;
        this.planServiceRepository = planServiceRepository;
        this.tenantRepository = tenantRepository;
    }


    @Transactional(readOnly=true)
    public List<Map<String,Object>> rows(Resource resource,Long branch){
        Class<?> type=entityType(resource);
        List<?> values = entities.catalogRows(type, branch, resource == Resource.BRANCH);
        HashMap<Long, Long> counts = new HashMap<Long,Long>();
        if(resource==Resource.STAFF)for(Member member:entities.unwrap(memberRepository.findByBranchIdAndIsActiveTrue(branch), Member.class))
            if(member.coachStaffId!=null)counts.merge(member.coachStaffId,1L,Long::sum);
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String,Object>>();
        for(Object value:values){
            Map<String, Object> row = project(resource,EntityMapper.values(value));
            if(resource==Resource.STAFF)row.put("managed_members",counts.getOrDefault(((Number)row.get("id")).longValue(),0L));
            rows.add(row);
        }
        return rows;
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> tenantRows(Resource resource,long tenant){
        List<?> values = switch (resource) {
            case TENANT -> tenantRepository.findById(tenant).stream().toList();
            case BRANCH -> branchRepository.findByTenantIdOrderByIdAsc(tenant);
            case LICENSE -> licenseSaleRepository.findByBranch_TenantId(tenant);
            default -> throw new IllegalArgumentException("Phạm vi đại lý không hợp lệ.");
        };
        return values.stream().map(e->project(resource,EntityMapper.values(e))).toList();
    }
    private Map<String,Object> project(Resource resource,Map<String,Object> original){
        if(original==null)return null;LinkedHashMap<String, Object> row = new LinkedHashMap<String,Object>();
        row.put(resource.key(), original.get(resource.key()));
        if (resource.scoped()) row.put("branch_id", original.get("branch_id"));
        for (String key : resource.fields) row.put(key, original.get(key));
        return row;
    }
    private Object entity(Resource resource,Long branch,Object key){
        Object id=resource==Resource.COST?new BranchMonthCostId(branch,
                key instanceof java.time.LocalDate date?date:java.time.LocalDate.parse(key.toString())):Long.valueOf(key.toString());
        Object entity=entities.fresh(entityType(resource),id);
        if(entity!=null&&resource.scoped()&&branch!=null&&!Objects.equals(EntityMapper.values(entity).get("branch_id"),branch))return null;
        return entity;
    }
    public Map<String,Object> find(Resource resource,Long branch,Object key){return project(resource,EntityMapper.values(entity(resource,branch,key)));}
    public Object create(Resource resource,Long branch,Map<String,Object> data){
        LinkedHashMap<String, Object> values = new LinkedHashMap<>(data);if(branch!=null&&resource.scoped())values.put("branch_id",branch);
        Object entity = EntityMapper.create(entityType(resource), values);
        Object saved = entities.save(entity);
        return saved instanceof BranchMonthCost cost ? cost.periodMonth : entities.identifier(saved);
    }
    public void update(Resource resource,Long branch,Object key,Map<String,Object> data) {
        Object target = entity(resource, branch, key);
        if (target == null) return;
        EntityMapper.apply(target, data);
        entities.save(target);
    }
    public void remove(Resource resource,Long branch,Object key){entities.remove(entity(resource,branch,key));}
    public List<Map<String,Object>> services(long branch,long plan){
        return entities.unwrap(planServiceRepository.findByBranchIdAndPlanIdOrderByServiceIdAsc(branch, plan), PlanService.class).stream()
                .map(link->RowUtil.of("service_id",link.serviceId)).toList();
    }
    public void replaceServices(long branch,long plan,List<Long> ids){
        List<PlanService> old = entities.unwrap(planServiceRepository.findByBranchIdAndPlanIdOrderByServiceIdAsc(branch, plan), PlanService.class);
        old.stream().filter(link->!ids.contains(link.serviceId)).forEach(entities::remove);
        Set<Long> existing = old.stream().map(link->link.serviceId).collect(java.util.stream.Collectors.toSet());
        for(long id:ids)if(!existing.contains(id)){
            PlanService link = new PlanService();
            link.planId = plan;
            link.serviceId = id;
            link.branchId = branch;
            planServiceRepository.save(link);
        }
    }
    public void lockBranch(long branch){entities.lockBranch(branch);}

    private Class<?> entityType(Resource resource) {
        return switch (resource) {
            case ATTENDANCE -> Attendance.class;
            case BRANCH -> Branch.class;
            case COST -> BranchMonthCost.class;
            case DAY_PASS -> DayPass.class;
            case EQUIPMENT -> Equipment.class;
            case REPAIR -> EquipmentRepair.class;
            case SERVICE -> GymService.class;
            case LICENSE -> LicenseSale.class;
            case MEMBER -> Member.class;
            case MEMBERSHIP -> Membership.class;
            case PLAN -> Plan.class;
            case STAFF -> StaffAccount.class;
            case TENANT -> Tenant.class;
        };
    }
}
