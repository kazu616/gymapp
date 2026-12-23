package vn.gymapp.backend.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.entity.*;

@Repository
@Transactional(readOnly=true)
public class Operations {
    private final EntityAccess db;
    private final ObjectMapper mapper;
    public Operations(EntityAccess db,ObjectMapper mapper){this.db=db;this.mapper=mapper;}
    public Map<String,Object> account(String username){return db.row(db.first(StaffAccount.class,"from StaffAccount s where s.username=?1 and s.isActive=true",username));}
    public Map<String,Object> account(long id){return db.row(db.first(StaffAccount.class,"from StaffAccount s where s.id=?1 and s.isActive=true",id));}
    public List<Membership> memberships(long branch){return db.query(Membership.class,"from Membership m where m.branchId=?1",branch);}
    public List<Plan> plans(long branch){return db.query(Plan.class,"from Plan p where p.branchId=?1",branch);}
    public boolean activeTenant(long tenant){return db.count("select count(t) from Tenant t where t.id=?1 and t.isActive=true",tenant)>0;}
    public String tenantName(long tenant){return db.first(String.class,"select t.legalName from Tenant t where t.id=?1",tenant);}
    public boolean branchBelongs(long branch,long tenant){return db.count("select count(b) from Branch b where b.id=?1 and b.tenantId=?2",branch,tenant)>0;}
    public List<Map<String,Object>> tenantBranches(long tenant){return db.rows(db.query(Branch.class,"from Branch b where b.tenantId=?1 order by b.id",tenant));}
    public String coachName(long branch,long staff){
        return db.first(String.class,"select s.fullName from StaffAccount s where s.branchId=?1 and s.id=?2",branch,staff);
    }
    public List<Map<String,Object>> staffAttendance(long branch,long staff,LocalDateTime from,LocalDateTime to){
        return db.query(Attendance.class,"from Attendance a where a.branchId=?1 and a.staffId=?2 and a.checkedInAt>=?3 and a.checkedInAt<?4 order by a.checkedInAt desc,a.id desc",branch,staff,from,to)
                .stream().map(a->Rows.of("id",a.id,"checked_in_at",a.checkedInAt,"checked_out_at",a.checkedOutAt)).toList();
    }
    public List<Map<String,Object>> memberHistory(long branch,long member){
        var rows=new ArrayList<Map<String,Object>>();
        for(var m:db.query(Membership.class,"from Membership m where m.branchId=?1 and m.memberId=?2 order by m.startsAt desc,m.id desc",branch,member)){
            var row=db.row(m);row.put("plan_name",db.get(Plan.class,m.planId).name);
            row.keySet().retainAll(Set.of("id","plan_name","starts_at","ends_at","paid_at","paid_amount_vnd","payment_method","renewed_from_id","voided_at","upgraded_from_id","credit_amount_vnd","superseded_at"));rows.add(row);
        }return rows;
    }
    public List<Map<String,Object>> activeLicenses(long branch,LocalDateTime now){
        var rows=db.rows(db.query(LicenseSale.class,"select l from LicenseSale l join l.branch b join b.tenant t where l.branchId=?1 and l.startsAt<=?2 and l.expiresAt>?2 and l.issuedAt is not null and b.isActive=true and t.isActive=true order by l.expiresAt desc",branch,now));
        var b=db.get(Branch.class,branch);for(var row:rows)row.put("tenant_id",b.tenantId);return rows;
    }
    public boolean licenseOverlap(long branch,LocalDateTime start,LocalDateTime end){
        return db.count("select count(l) from LicenseSale l where l.branchId=?1 and l.revokedAt is null and l.issuedAt is not null and l.startsAt<?2 and l.expiresAt>?3",branch,end,start)>0;
    }
    public boolean planUsed(long branch,long plan,LocalDateTime now){
        return db.count("select count(m) from Membership m where m.branchId=?1 and m.planId=?2",branch,plan)>0
            ||db.count("select count(d) from DayPass d where d.branchId=?1 and d.planId=?2",branch,plan)>0||pendingOrders(branch,plan,now);
    }
    private boolean pendingOrders(long branch,long plan,LocalDateTime now){return db.count("select count(o) from PaymentOrder o where o.branchId=?1 and o.planId=?2 and o.status='PENDING' and o.expiresAt>?3",branch,plan,now)>0;}
    public boolean planHasPendingUsage(long branch,long plan,LocalDateTime now,boolean canUseToday){
        if(db.count("select count(d) from DayPass d where d.branchId=?1 and d.planId=?2 and d.voidedAt is null and (d.visitOn>?3 or (d.visitOn=?3 and ?4=true)) and not exists(select a.id from Attendance a where a.dayPassId=d.id)",branch,plan,now.toLocalDate(),canUseToday)>0)return true;
        return pendingOrders(branch,plan,now)||db.count("select count(a) from Attendance a left join a.membership m left join a.dayPass d where a.branchId=?1 and a.checkedOutAt is null and (m.planId=?2 or d.planId=?2)",branch,plan)>0;
    }
    public boolean serviceInActivePlan(long branch,long service){return db.count("select count(s) from PlanService s join s.plan p where s.branchId=?1 and s.serviceId=?2 and p.isActive=true",branch,service)>0;}
    public boolean overlappingMembership(long branch,long member,LocalDateTime starts,LocalDateTime ends){return db.count("select count(m) from Membership m where m.branchId=?1 and m.memberId=?2 and m.voidedAt is null and m.startsAt<?3 and coalesce(m.supersededAt,m.endsAt)>?4",branch,member,ends,starts)>0;}
    public Map<String,Object> currentMembership(long branch,long member,LocalDateTime now){
        var m=db.first(Membership.class,"from Membership m where m.branchId=?1 and m.memberId=?2 and m.voidedAt is null and m.supersededAt is null and m.startsAt<=?3 and m.endsAt>?3 order by m.endsAt desc",branch,member,now);
        return m==null?null:Rows.of("id",m.id,"access_windows",db.get(Plan.class,m.planId).accessWindows);
    }
    public boolean cardTaken(long branch,String card,LocalDate today){
        return db.count("select count(d) from DayPass d where d.branchId=?1 and d.nfcUid=?2 and d.visitOn=?3 and (exists(select a.id from Attendance a where a.dayPassId=d.id and a.checkedOutAt is null) or (d.voidedAt is null and not exists(select a.id from Attendance a where a.dayPassId=d.id)))",branch,card,today)>0
                ||db.count("select count(a) from Attendance a where a.branchId=?1 and a.nfcUid=?2 and a.checkedOutAt is null",branch,card)>0;
    }
    public boolean remainingMembership(long branch,long member,LocalDateTime now){return db.count("select count(m) from Membership m where m.branchId=?1 and m.memberId=?2 and m.voidedAt is null and m.supersededAt is null and m.endsAt>?3",branch,member,now)>0;}
    public boolean pendingMembership(long branch,long member,LocalDateTime now){return db.count("select count(m) from Membership m where m.branchId=?1 and m.memberId=?2 and m.voidedAt is null and m.supersededAt is null and m.startsAt>?3",branch,member,now)>0;}
    public Map<String,Object> identityVisit(long branch,String code,Long member,Long staff,boolean open){
        String condition=member!=null?"m.memberId=?2":staff!=null?"a.staffId=?2":"a.dayPassId is not null and a.nfcUid=?2";
        return db.row(db.first(Attendance.class,"select a from Attendance a left join a.membership m where a.branchId=?1 and "+condition+(open?" and a.checkedOutAt is null":"")+" order by a.checkedInAt desc,a.id desc",branch,member!=null?member:staff!=null?staff:code));
    }
    public Map<String,Object> defaultDayPlan(long branch){return db.row(db.first(Plan.class,"from Plan p where p.branchId=?1 and p.kind='DAY_PASS' and p.isActive=true and p.durationUnit='DAY' and p.durationValue=1 order by case when p.code='GT0' then 0 else 1 end,p.id",branch));}
    public List<Map<String,Object>> guestCodePool(long branch,LocalDateTime now){
        String prefix="GN"+branch+"-";var codes=new HashSet<String>();var busy=new HashSet<String>();
        var checkedOut=new HashSet<>(db.query(Long.class,"select a.dayPassId from Attendance a join a.dayPass d where a.branchId=?1 and a.checkedOutAt is not null and d.visitOn=?2",branch,now.toLocalDate()));
        for(var a:db.query(Attendance.class,"from Attendance a where a.branchId=?1 and a.checkedOutAt is null",branch))busy.add(a.nfcUid);
        for(var d:db.query(DayPass.class,"from DayPass d where d.branchId=?1",branch)){
            if(d.nfcUid.startsWith(prefix))codes.add(d.nfcUid);
            if(d.visitOn.equals(now.toLocalDate())&&d.voidedAt==null&&!checkedOut.contains(d.id))busy.add(d.nfcUid);
        }
        for(var o:db.query(PaymentOrder.class,"from PaymentOrder o where o.branchId=?1 and o.intent='DAY_PASS'",branch))try{
            String code=mapper.readTree(o.requestPayload).path("nfc_uid").asText();if(code.startsWith(prefix))codes.add(code);
            if(o.status.equals("PENDING")&&o.expiresAt.isAfter(now))busy.add(code);
        }catch(java.io.IOException e){throw new IllegalStateException("Dữ liệu giữ mã không hợp lệ.",e);}
        return codes.stream().sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).map(code->Rows.of("code",code,"busy",busy.contains(code))).toList();
    }
    public Map<String,Object> dayForCard(long branch,String card,LocalDate date){
        var d=db.first(DayPass.class,"from DayPass d where d.branchId=?1 and d.nfcUid=?2 and d.visitOn=?3 and d.voidedAt is null order by d.id desc",branch,card,date);
        if(d==null)return null;var a=db.first(Attendance.class,"from Attendance a where a.dayPassId=?1",d.id);
        return Rows.of("id",d.id,"access_windows",db.get(Plan.class,d.planId).accessWindows,"used",a==null?null:a.id);
    }
    @Transactional
    public void checkout(long branch,long id,LocalDateTime now){
        var a=db.get(Attendance.class,id);if(a!=null&&a.branchId==branch&&a.checkedOutAt==null)db.update(a,Map.of("checked_out_at",now));
    }
    public boolean openRepair(long branch,long equipment,long excluded){return db.count("select count(r) from EquipmentRepair r where r.branchId=?1 and r.equipmentId=?2 and r.id<>?3 and r.finishedAt is null",branch,equipment,excluded)>0;}
    public List<Map<String,Object>> equipmentQuantity(long branch){
        var groups=new LinkedHashMap<List<Object>,Map<String,Object>>();
        for(var e:db.query(Equipment.class,"from Equipment e where e.branchId=?1 order by e.name,e.status",branch)){
            var key=Arrays.<Object>asList(e.name,e.modelName,e.status);var row=groups.computeIfAbsent(key,k->Rows.of("name",e.name,"model_name",e.modelName,"status",e.status,"quantity",0L,"total_vnd",BigDecimal.ZERO));
            row.put("quantity",(Long)row.get("quantity")+1);row.put("total_vnd",((BigDecimal)row.get("total_vnd")).add(e.unitPriceVnd));
        }return new ArrayList<>(groups.values());
    }
}
