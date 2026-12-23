package vn.gymapp.backend.service.report;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.Map.Entry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.membership.MembershipData;
import vn.gymapp.backend.service.dto.report.ConversionStats;
import vn.gymapp.backend.service.dto.report.LicenseRevenue;
import vn.gymapp.backend.service.dto.report.MonthlyAmounts;
import vn.gymapp.backend.service.mapper.MembershipMapper;

@Service
@Transactional(readOnly=true)
public class ReportQueryService {
    private final EntityRepository db;
    private final DayPassRepository dayPassRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    private final LicenseSaleRepository licenseSaleRepository;
    private final MembershipRepository membershipRepository;

    public ReportQueryService(
            EntityRepository db,
            DayPassRepository dayPassRepository,
            EquipmentRepairRepository equipmentRepairRepository,
            LicenseSaleRepository licenseSaleRepository,
            MembershipRepository membershipRepository) {
        this.db = db;
        this.dayPassRepository = dayPassRepository;
        this.equipmentRepairRepository = equipmentRepairRepository;
        this.licenseSaleRepository = licenseSaleRepository;
        this.membershipRepository = membershipRepository;
    }

    public LicenseRevenue platform(LocalDateTime from,LocalDateTime to){
        List<LicenseSale> rows = db.unwrap(licenseSaleRepository.paidBetween(from, to), LicenseSale.class);
        return new LicenseRevenue(rows.size(), rows.stream().map(l->l.amountVnd).reduce(BigDecimal.ZERO,BigDecimal::add));
    }
    public MonthlyAmounts amounts(long branch,LocalDateTime from,LocalDateTime to){
        List<Membership> members = db.unwrap(membershipRepository.paidBetween(branch, from, to), Membership.class);
        List<DayPass> days = db.unwrap(dayPassRepository.paidBetween(branch, from, to), DayPass.class);
        List<EquipmentRepair> repairs = db.unwrap(equipmentRepairRepository.finishedBetween(branch, from, to), EquipmentRepair.class);
        BranchMonthCost cost = db.get(BranchMonthCost.class,new BranchMonthCostId(branch,from.toLocalDate()));
        return new MonthlyAmounts(members.stream().map(m->m.paidAmountVnd).reduce(BigDecimal.ZERO,BigDecimal::add),
            days.stream().map(d->d.paidAmountVnd).reduce(BigDecimal.ZERO,BigDecimal::add),
            repairs.stream().map(r->r.costVnd).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),
            cost==null?null:cost.electricityKwh.multiply(cost.electricityRateVnd),
            cost==null?null:cost.waterM3.multiply(cost.waterRateVnd),cost==null?null:cost.payrollVnd,
            cost==null?null:cost.otherOperatingVnd);
    }
    public List<MembershipData> renewalCandidates(long branch,LocalDateTime from,LocalDateTime to){
        return db.unwrap(membershipRepository.renewalCohort(branch, from, to), Membership.class)
                .stream().map(MembershipMapper::toMembershipData).toList();
    }
    public List<MembershipData> renewalChildren(long branch){
        return db.unwrap(membershipRepository.findByBranchIdAndVoidedAtIsNullAndRenewedFromIdIsNotNull(branch), Membership.class)
                .stream().map(MembershipMapper::toMembershipData).toList();
    }
    public ConversionStats conversions(long branch,LocalDateTime from,LocalDateTime to){
        HashMap<String, LocalDateTime> guests = new HashMap<String,LocalDateTime>();HashMap<String, LocalDateTime> members = new HashMap<String,LocalDateTime>();long unidentified=0;
        for(DayPass d:db.unwrap(dayPassRepository.findByBranchIdAndVoidedAtIsNull(branch), DayPass.class)){
            if(d.guestPhoneKey==null){if(!d.paidAt.isBefore(from)&&d.paidAt.isBefore(to))unidentified++;}
            else guests.merge(Base64.getEncoder().encodeToString(d.guestPhoneKey),d.paidAt,(a,b)->a.isBefore(b)?a:b);
        }
        for(Membership m:db.unwrap(membershipRepository.findByBranchIdAndVoidedAtIsNull(branch), Membership.class))
            members.merge(Base64.getEncoder().encodeToString(m.buyerPhoneKey),m.paidAt,(a,b)->a.isBefore(b)?a:b);
        long eligible=0,converted=0;
        for(Entry<String, LocalDateTime> guest:guests.entrySet()){
            LocalDateTime first = guest.getValue();LocalDateTime member = members.get(guest.getKey());
            if(first.isBefore(from)||!first.isBefore(to)||member!=null&&!member.isAfter(first))continue;
            eligible++;if(member!=null&&!member.isAfter(first.plusDays(30)))converted++;
        }
        return new ConversionStats(eligible, converted, unidentified);
    }
}
