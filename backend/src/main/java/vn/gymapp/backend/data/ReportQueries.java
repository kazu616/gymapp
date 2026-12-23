package vn.gymapp.backend.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.entity.*;

@Repository
@Transactional(readOnly=true)
public class ReportQueries {
    private final EntityAccess db;
    public ReportQueries(EntityAccess db){this.db=db;}
    public Map<String,Object> platform(LocalDateTime from,LocalDateTime to){
        var rows=db.query(LicenseSale.class,"from LicenseSale l where l.paidAt>=?1 and l.paidAt<?2",from,to);
        return Rows.of("license_sales",(long)rows.size(),"license_revenue_vnd",rows.stream().map(l->l.amountVnd).reduce(BigDecimal.ZERO,BigDecimal::add));
    }
    public Map<String,Object> amounts(long branch,LocalDateTime from,LocalDateTime to){
        var members=db.query(Membership.class,"from Membership m where m.branchId=?1 and m.paidAt>=?2 and m.paidAt<?3 and m.voidedAt is null",branch,from,to);
        var days=db.query(DayPass.class,"from DayPass d where d.branchId=?1 and d.paidAt>=?2 and d.paidAt<?3 and d.voidedAt is null",branch,from,to);
        var repairs=db.query(EquipmentRepair.class,"from EquipmentRepair r where r.branchId=?1 and r.finishedAt>=?2 and r.finishedAt<?3",branch,from,to);
        var cost=db.get(BranchMonthCost.class,new BranchMonthCostId(branch,from.toLocalDate()));
        return Rows.of("membership_vnd",members.stream().map(m->m.paidAmountVnd).reduce(BigDecimal.ZERO,BigDecimal::add),
            "day_pass_vnd",days.stream().map(d->d.paidAmountVnd).reduce(BigDecimal.ZERO,BigDecimal::add),
            "repairs_vnd",repairs.stream().map(r->r.costVnd).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),
            "electricity_vnd",cost==null?null:cost.electricityKwh.multiply(cost.electricityRateVnd),
            "water_vnd",cost==null?null:cost.waterM3.multiply(cost.waterRateVnd),"payroll_vnd",cost==null?null:cost.payrollVnd,
            "other_vnd",cost==null?null:cost.otherOperatingVnd);
    }
    public List<Membership> renewalCandidates(long branch,LocalDateTime from,LocalDateTime to){
        return db.query(Membership.class,"from Membership m where m.branchId=?1 and m.voidedAt is null and m.supersededAt is null and m.endsAt>?2 and m.endsAt<=?3",branch,from,to);
    }
    public List<Membership> renewalChildren(long branch){
        return db.query(Membership.class,"from Membership n where n.branchId=?1 and n.voidedAt is null and n.renewedFromId is not null",branch);
    }
    public Map<String,Object> conversions(long branch,LocalDateTime from,LocalDateTime to){
        var guests=new HashMap<String,LocalDateTime>();var members=new HashMap<String,LocalDateTime>();long unidentified=0;
        for(var d:db.query(DayPass.class,"from DayPass d where d.branchId=?1 and d.voidedAt is null",branch)){
            if(d.guestPhoneKey==null){if(!d.paidAt.isBefore(from)&&d.paidAt.isBefore(to))unidentified++;}
            else guests.merge(Base64.getEncoder().encodeToString(d.guestPhoneKey),d.paidAt,(a,b)->a.isBefore(b)?a:b);
        }
        for(var m:db.query(Membership.class,"from Membership m where m.branchId=?1 and m.voidedAt is null",branch))
            members.merge(Base64.getEncoder().encodeToString(m.buyerPhoneKey),m.paidAt,(a,b)->a.isBefore(b)?a:b);
        long eligible=0,converted=0;
        for(var guest:guests.entrySet()){
            var first=guest.getValue();var member=members.get(guest.getKey());
            if(first.isBefore(from)||!first.isBefore(to)||member!=null&&!member.isAfter(first))continue;
            eligible++;if(member!=null&&!member.isAfter(first.plusDays(30)))converted++;
        }
        return Rows.of("eligible",eligible,"converted",converted,"unidentified_bills",unidentified);
    }
}
