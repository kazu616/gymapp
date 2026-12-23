package vn.gymapp.backend.service;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import vn.gymapp.backend.data.Catalog;
import vn.gymapp.backend.data.Catalog.Resource;
import vn.gymapp.backend.data.CatalogFilter;
import vn.gymapp.backend.data.Operations;
import static vn.gymapp.backend.data.Catalog.Resource.*;
import static vn.gymapp.backend.service.Inputs.*;

@Service
public class Directory {
    private final Catalog catalog;
    private final Operations operations;
    private final Access access;
    private final BankQr bankQr;

    public Directory(Catalog catalog, Operations operations, Access access,BankQr bankQr) {
        this.catalog=catalog;
        this.operations=operations;
        this.access=access;
        this.bankQr=bankQr;
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> list(Access.User user, Resource resource, String keyword, int offset,List<CatalogFilter> filters) {
        Long branch=readScope(user,resource);
        if (offset<0 || offset>100_000) throw Problem.invalid("Trang không hợp lệ.");
        List<CatalogFilter> validated;
        try { validated=CatalogFilter.validate(resource,filters); }
        catch(IllegalArgumentException e) { throw Problem.invalid(e.getMessage()); }
        var now=access.now();
        var snapshot=resource==MEMBER?memberSnapshot(branch,now):null;
        var candidates=user.tenantAdmin() && Set.of(TENANT,BRANCH,LICENSE).contains(resource)
                ?catalog.tenantRows(resource,access.tenant(user)):catalog.rows(resource,branch);
        if(resource==BRANCH)for(var row:candidates)
            row.put("tenant_name",find(TENANT,null,number(row,"tenant_id")).get("legal_name"));
        if(resource==LICENSE)for(var row:candidates)
            row.put("branch_name",find(BRANCH,null,number(row,"branch_id")).get("name"));
        if(user.coach() && resource==MEMBER)candidates=candidates.stream()
                .filter(row->Objects.equals(row.get("coach_staff_id"),user.id())).toList();
        for(var row:candidates) {
            if(snapshot!=null)row.putAll(snapshot.filterFields(number(row,"id")));
            if(resource==STAFF)row.put("access_code","NV"+row.get("id"));
        }
        var rows=candidates.stream()
                .filter(row->keyword.isBlank() || RowSearch.normalized(row.values().toString()).contains(RowSearch.normalized(keyword)))
                .filter(row->validated.stream().allMatch(filter->RowSearch.matches(row,filter)))
                .sorted((a,b)->{
                    Object left=a.get(resource.key()),right=b.get(resource.key());
                    return left instanceof Number x&&right instanceof Number y?Long.compare(y.longValue(),x.longValue()):right.toString().compareTo(left.toString());
                }).skip(offset).limit(100).toList();
        if(snapshot!=null)for(var row:rows) {
            memberPlan(snapshot,row,now);
            if(user.coach())coachView(row);
        }
        return rows;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> get(Access.User user, Resource resource,Object key) {
        Long branch=readScope(user,resource);
        if(resource==BRANCH && branch!=null && id(Map.of("id",key),"id")!=branch) throw Problem.forbidden();
        var row=new LinkedHashMap<>(find(resource,branch,key));
        verifyTenantResource(user,resource,row);
        if(user.coach() && resource==MEMBER && !Objects.equals(row.get("coach_staff_id"),user.id()))
            throw Problem.missing("Không tìm thấy học viên trong danh sách phụ trách.");
        if(resource==MEMBER) {
            row.put("access_code",row.get("id").toString());
            row.put("coach_staff_name",row.get("coach_staff_id")==null?null:operations.coachName(branch,number(row,"coach_staff_id")));
            var now=access.now();
            memberPlan(memberSnapshot(branch,now),row,now);
            if(!user.coach())row.put("membership_history",operations.memberHistory(branch,number(row,"id")));
            if(user.coach()) {
                row.put("plan_services",row.get("plan_id")==null?List.of():planServices(branch,number(row,"plan_id")));
                coachView(row);
            }
        }
        if(resource==PLAN) row.put("service_ids",catalog.services(branch,id(row,"id")).stream()
                .map(link->link.get("service_id").toString()).reduce((a,b)->a+","+b).orElse(""));
        if(resource==STAFF) row.put("access_code","NV"+row.get("id"));
        if(resource==PLAN) row.put("services",planServices(branch,Long.parseLong(key.toString())));
        return row;
    }

    private List<Map<String,Object>> planServices(long branch,long plan) {
        return catalog.services(branch,plan).stream().map(link->find(SERVICE,branch,number(link,"service_id"))).toList();
    }

    private void coachView(Map<String,Object> row) {
        row.keySet().removeAll(Set.of("access_code","package_value_vnd","current_plan_price_vnd","has_renewal","can_buy","can_renew","can_upgrade"));
    }

    private void verifyTenantResource(Access.User user,Resource resource,Map<String,Object> row) {
        if(!user.tenantAdmin())return;
        if(resource==TENANT && number(row,"id")!=access.tenant(user))throw Problem.missing("Không tìm thấy đại lý.");
        if(resource==BRANCH)access.ownsBranch(user,number(row,"id"));
        if(resource==LICENSE)access.ownsBranch(user,number(row,"branch_id"));
    }

    private MemberSnapshot memberSnapshot(long branch,LocalDateTime now) {
        return new MemberSnapshot(operations.memberships(branch),operations.plans(branch),now);
    }

    private void memberPlan(MemberSnapshot snapshot,Map<String,Object> row,LocalDateTime now) {
        long member=number(row,"id");
        var plan=snapshot.plan(member);
        row.put("plan_name",null);
        row.put("plan_starts_at",null);
        row.put("plan_ends_at",null);
        row.put("membership_status","NONE");
        row.put("can_renew",false);
        row.put("can_buy",active(row.get("is_active")) && !snapshot.hasRemaining(member));
        row.put("can_upgrade",false);
        if(plan==null) return;
        row.putAll(plan);
        var starts=datetime(plan.get("plan_starts_at"));
        var ends=datetime(plan.get("plan_ends_at"));
        boolean renewed=active(plan.get("has_renewal"));
        row.putAll(snapshot.filterFields(member));
        row.put("can_renew",active(row.get("is_active")) && active(plan.get("plan_active")) && !renewed
                && now.isBefore(MemberSnapshot.renewalDeadline(ends)));
        row.put("can_upgrade",active(row.get("is_active")) && !now.isBefore(starts) && now.isBefore(ends)
                && !snapshot.hasPending(member));
    }

    private Long readScope(Access.User user,Resource resource) {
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

    public Map<String,Object> find(Resource resource, Long branch,Object key) {
        var row=catalog.find(resource,branch,key);
        if(row==null) throw Problem.missing("Không tìm thấy dữ liệu trong phạm vi hiện tại.");
        return row;
    }

    private Long lockScope(Access.User user,Resource resource) {
        Long branch=readScope(user,resource);
        if(branch!=null) {
            if(resource==MEMBER) access.sell(user); else access.manage(user);
            catalog.lockBranch(branch);
            access.branch(user);
        }
        return branch;
    }

    long lockOperations(Access.User user,boolean sale) {
        if(sale) access.sell(user);
        if(user.branchId()==null) throw Problem.forbidden();
        catalog.lockBranch(user.branchId());
        return access.branch(user);
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Object save(Access.User user,Resource resource,Object key,Map<String,Object> form) {
        if(Set.of(LICENSE,ATTENDANCE,DAY_PASS,MEMBERSHIP).contains(resource)) throw Problem.forbidden();
        Long branch=lockScope(user,resource);
        if(user.tenantAdmin() && resource==TENANT && key==null)throw Problem.forbidden();
        if(resource==BRANCH && branch!=null && (key==null || id(Map.of("id",key),"id")!=branch)) throw Problem.forbidden();
        if(resource==COST && key!=null && form.get("period_month")!=null && !key.toString().equals(form.get("period_month").toString()))
            throw Problem.invalid("Không thể đổi tháng của một kỳ đã lưu.");

        Map<String,Object> previous=key==null?Map.of():find(resource,branch,key);
        if(key!=null)verifyTenantResource(user,resource,previous);
        var changes=new LinkedHashMap<String,Object>();
        for(String field:resource.fields) {
            if(form.containsKey(field)) {
                String val=text(form,field);
                if (field.equals("is_active") && val!=null && !Set.of("true","false").contains(val.toLowerCase(Locale.ROOT)))
                    throw Problem.invalid("is_active chỉ nhận true hoặc false.");
                changes.put(field,field.equals("is_active") && val!=null? Boolean.valueOf(val):val);
            }
        }
        if(resource==BRANCH && branch!=null) changes.keySet().removeAll(Set.of("tenant_id","is_active"));
        if(user.tenantAdmin() && resource==BRANCH) {
            if(form.get("tenant_id")!=null && id(form,"tenant_id")!=access.tenant(user))throw Problem.forbidden();
            changes.put("tenant_id",access.tenant(user));
        }
        if(user.tenantAdmin() && resource==TENANT)changes.keySet().removeAll(Set.of("code","is_active"));
        if (changes.isEmpty() && key==null) throw Problem.invalid("Cần nhập dữ liệu.");
        var merged=new LinkedHashMap<>(previous);
        merged.putAll(changes);

        if(resource==TENANT) requiredFields(merged,"code","legal_name","representative_name","representative_phone");
        if(resource==BRANCH) {
            requiredFields(merged,"tenant_id","code","name","opened_on","opens_at","closes_at","payment_methods");
            if(!time(merged.get("opens_at")).isBefore(time(merged.get("closes_at"))))
                throw Problem.invalid("Giờ mở phải trước giờ đóng.");
            options(required(merged,"payment_methods"),Set.of("CASH","TRANSFER","CARD"),false);
            if(changes.keySet().stream().anyMatch(Set.of("bank_name","bank_account_no","bank_account_holder")::contains)
                    && List.of("bank_name","bank_account_no","bank_account_holder").stream().anyMatch(field->text(merged,field)!=null)) {
                var recipient=bankQr.recipient(merged);
                changes.put("bank_name",recipient.get("bank_name"));
                changes.put("bank_account_no",recipient.get("bank_account_no"));
                changes.put("bank_account_holder",recipient.get("bank_account_holder"));
            }
        }
        if(resource==MEMBER) {
            requiredFields(merged,"full_name","phone_e164");
            if(changes.containsKey("phone_e164")) changes.put("phone_e164",phone(required(merged,"phone_e164")));
            if(merged.get("coach_staff_id")!=null) {
                var coach=find(STAFF,branch,id(merged,"coach_staff_id"));
                if(!"PT".equals(coach.get("role")) || !active(coach.get("is_active"))) throw Problem.invalid("PT phải đang hoạt động.");
            }
        }
        if(resource==STAFF) {
            requiredFields(merged,"full_name","role");
            if(!Set.of("BRANCH_ADMIN","PT","ATTENDANT").contains(merged.get("role"))) throw Problem.invalid("Chức vụ không hợp lệ.");
            String password=text(form,"password");
            if(password!=null) changes.put("password_hash",access.hash(password));
            if (merged.get("username")!=null && key==null && password==null) throw Problem.invalid("Nhập mật khẩu cho tài khoản mới.");
            if(changes.containsKey("username") && changes.get("username")==null) changes.put("password_hash",null);
            if(password!=null && merged.get("username")==null) throw Problem.invalid("Nhập tên đăng nhập trước khi đặt mật khẩu.");
        }
        if(resource==SERVICE) {
            requiredFields(merged,"code","name");
            if(key!=null && Boolean.FALSE.equals(changes.get("is_active"))
                    && operations.serviceInActivePlan(branch,Long.parseLong(key.toString())))
                throw Problem.conflict("Dịch vụ còn nằm trong gói đang hoạt động.");
        }
        List<Long> serviceIds=null;
        if(resource==PLAN) {
            requiredFields(merged,"code","name","kind","duration_value","duration_unit","access_windows","list_price_vnd");
            options(required(merged,"access_windows"),Set.of("AM","PM","ALL_DAY"),true);
            amount(merged,"list_price_vnd");
            if(key==null || form.containsKey("service_ids")) {
                String ids=required(form,"service_ids");
                serviceIds=Arrays.stream(ids.split(",")).map(String::trim).map(Long::valueOf).distinct().sorted().toList();
                if(serviceIds.isEmpty()) throw Problem.invalid("Chọn ít nhất một dịch vụ.");
                if (key!=null) {
                    var oldIds=catalog.services(branch,Long.parseLong(key.toString())).stream().map(row->number(row,"service_id")).toList();
                    if(oldIds.equals(serviceIds)) serviceIds=null;
                }
                if(serviceIds!=null) for(long service:serviceIds)
                    if(!active(find(SERVICE,branch,service).get("is_active"))) throw Problem.invalid("Dịch vụ đã ngừng hoạt động.");
            }
            if(key!=null) {
                long plan=Long.parseLong(key.toString());
                boolean eligibilityChanged=List.of("kind","duration_value","duration_unit","access_windows").stream()
                    .anyMatch(f->changes.containsKey(f) && !Objects.equals(String.valueOf(changes.get(f)),String.valueOf(previous.get(f))));
                if((eligibilityChanged || serviceIds!=null) && operations.planUsed(branch,plan,access.now()))
                    throw Problem.conflict("Gói đã có lịch sử mua. Hãy tạo phiên bản gói mới để đổi thời hạn, dịch vụ hoặc khung giờ.");
                if(Boolean.FALSE.equals(changes.get("is_active")) && active(previous.get("is_active"))) stopGuard(branch,plan,previous);
            }
        }
        if(resource==EQUIPMENT) {
            requiredFields(merged,"asset_code","name","status","unit_price_vnd");
            amount(merged,"unit_price_vnd");
        }
        if(resource==REPAIR) {
            requiredFields(merged,"equipment_id","started_at");
            long equipment=id(merged,"equipment_id");
            find(EQUIPMENT,branch,equipment);
            if(key!=null && !Objects.equals(String.valueOf(previous.get("equipment_id")),String.valueOf(merged.get("equipment_id"))))
                throw Problem.invalid("Phiếu sửa phải giữ thiết bị ban đầu.");
            if(merged.get("finished_at")==null && operations.openRepair(branch,equipment,key==null?0:Long.parseLong(key.toString())))
                throw Problem.conflict("Thiết bị đã có một phiếu sửa đang mở.");
            if(merged.get("finished_at")!=null) amount(merged,"cost_vnd");
        }
        if(resource==COST)
            requiredFields(merged,"period_month","electricity_kwh","electricity_rate_vnd","water_m3","water_rate_vnd","payroll_vnd");

        Object result=key;
        if(key==null) result=catalog.create(resource,branch,changes);
        else catalog.update(resource,branch,key,changes);
        if(serviceIds!=null) catalog.replaceServices(branch,Long.parseLong(result.toString()),serviceIds);
        if(resource==REPAIR) {
            String status=merged.get("finished_at")==null?"IN_REPAIR":"ACTIVE";
            if(!status.equals("ACTIVE") || !operations.openRepair(branch,id(merged,"equipment_id"),0))
                catalog.update(EQUIPMENT,branch,id(merged,"equipment_id"),Map.of("status",status));
        }
        return result;
    }

    private void stopGuard(long branch,long plan,Map<String,Object> current) {
        var now=access.now();
        var shop=find(BRANCH,null,branch);
        LocalTime closes=time(shop.get("closes_at"));
        String windows=current.get("access_windows").toString();
        LocalTime last=windows.equals("AM")?LocalTime.of(7,0):windows.contains("PM")?LocalTime.of(21,0):closes;
        if(closes.isBefore(last)) last=closes;
        if(memberSnapshot(branch,now).holdsPlan(plan)
                || operations.planHasPendingUsage(branch,plan,now,now.toLocalTime().isBefore(last)))
            throw Problem.conflict("Gói còn hội viên sử dụng, chờ hiệu lực, còn hạn gia hạn hoặc có bill/lượt đang mở.");
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void remove(Access.User user,Resource resource,Object key) {
        if(Set.of(LICENSE,ATTENDANCE,DAY_PASS,MEMBERSHIP,REPAIR).contains(resource)) throw Problem.forbidden();
        Long branch=lockScope(user,resource);
        if(user.tenantAdmin() && resource==TENANT)throw Problem.forbidden();
        if(resource==BRANCH && branch!=null) throw Problem.forbidden();
        var row=find(resource,branch,key);
        verifyTenantResource(user,resource,row);
        if(resource==PLAN) {
            stopGuard(branch,Long.parseLong(key.toString()),row);
            if(operations.planUsed(branch,Long.parseLong(key.toString()),access.now())) {
                catalog.update(resource,branch,key,Map.of("is_active",false));
                return;
            }
            catalog.replaceServices(branch,Long.parseLong(key.toString()),List.of());
        }
        if(Set.of(MEMBER,STAFF,SERVICE,TENANT,BRANCH).contains(resource)) {
            if(resource==SERVICE && operations.serviceInActivePlan(branch,Long.parseLong(key.toString())))
                throw Problem.conflict("Dịch vụ còn nằm trong gói đang hoạt động.");
            catalog.update(resource,branch,key,Map.of("is_active",false));
            return;
        }
        catalog.remove(resource,branch,key);
    }

    @Transactional
    public long createManager(Access.User user,long branch,Map<String,Object> form) {
        if(user.tenantAdmin())access.ownsBranch(user,branch);else access.platform(user);
        catalog.lockBranch(branch);
        find(BRANCH,null,branch);
        return (long)catalog.create(STAFF,branch,Map.of("full_name",required(form,"full_name"),"role","BRANCH_ADMIN",
                "username",required(form,"username"),"password_hash",access.hash(required(form,"password"))));
    }

    @Transactional
    public long createOwner(Access.User user,long tenant,Map<String,Object> form) {
        access.platform(user);
        find(TENANT,null,tenant);
        return (long)catalog.create(STAFF,null,Map.of("tenant_id",tenant,"full_name",required(form,"full_name"),
                "role","TENANT_ADMIN","username",required(form,"username"),"password_hash",access.hash(required(form,"password"))));
    }

    private void requiredFields(Map<String,Object> data,String... fields) {
        for(String field:fields) required(data,field);
    }

    private void options(String raw,Set<String> options,boolean singletonAllDay) {
        var selected=Arrays.asList(raw.split(",",-1));
        if(!options.containsAll(selected) || new HashSet<>(selected).size()!=selected.size()
                || singletonAllDay && selected.contains("ALL_DAY") && selected.size()!=1)
            throw Problem.invalid("Danh sách giá trị lựa chọn không hợp lệ.");
    }
}
