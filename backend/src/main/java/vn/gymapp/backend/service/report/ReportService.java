package vn.gymapp.backend.service.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.branch.TenantQueryService;
import vn.gymapp.backend.service.dto.account.BranchSummary;
import vn.gymapp.backend.service.dto.membership.MembershipData;
import vn.gymapp.backend.service.dto.report.ConversionStats;
import vn.gymapp.backend.service.dto.report.EquipmentSummary;
import vn.gymapp.backend.service.dto.report.LicenseRevenue;
import vn.gymapp.backend.service.dto.report.MonthlyAmounts;
import vn.gymapp.backend.service.dto.report.RenewalStats;
import vn.gymapp.backend.service.equipment.EquipmentQueryService;
import vn.gymapp.backend.util.MembershipLookup;
import vn.gymapp.backend.util.TenantReportCalculator;

@Service
public class ReportService {
    private final AccessService access;
    private final ReportQueryService queries;
    private final TenantQueryService tenantQueries;
    private final EquipmentQueryService equipmentQueries;

    public ReportService(
            AccessService access,
            ReportQueryService queries,
            TenantQueryService tenantQueries,
            EquipmentQueryService equipmentQueries) {
        this.access = access;
        this.queries = queries;
        this.tenantQueries = tenantQueries;
        this.equipmentQueries = equipmentQueries;
    }

    public Map<String,Object> month(SessionUser user,String month) {
        YearMonth period = YearMonth.parse(month);
        LocalDateTime from = period.atDay(1).atStartOfDay();
        LocalDateTime to = period.plusMonths(1).atDay(1).atStartOfDay();
        if (user.platform()) {
            LicenseRevenue revenue = queries.platform(from, to);
            return Map.of("license_sales", revenue.sales(), "license_revenue_vnd", revenue.revenueVnd());
        }
        access.manage(user);
        if(user.tenantAdmin()) {
            long tenant=access.tenant(user);
            if(user.branchId()!=null) {
                access.ownsBranch(user,user.branchId());
                return branchMonth(user.branchId(),month,from,to);
            }
            ArrayList<Map<String, Object>> branches = new ArrayList<Map<String,Object>>();
            for(BranchSummary branch : tenantQueries.tenantBranches(tenant)) {
                Map<String, Object> report = branchMonth(branch.id(),month,from,to);
                report.put("branch_id",branch.id());report.put("branch_name",branch.name());branches.add(report);
            }
            Map<String, Object> result = TenantReportCalculator.combine(month,branches);
            result.put("tenant_name",tenantQueries.tenantName(tenant));
            result.put("renewals_final",!access.now().isBefore(to.plusDays(3)));
            result.put("conversion_final",!access.now().isBefore(to.plusDays(30)));
            return result;
        }
        return branchMonth(access.branch(user),month,from,to);
    }

    private Map<String,Object> branchMonth(long branch,String month,LocalDateTime from,LocalDateTime to) {
        MonthlyAmounts amounts = queries.amounts(branch, from, to);
        RenewalStats renewals = renewals(branch, from, to);
        ConversionStats conversions = queries.conversions(branch, from, to);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("membership_vnd", amounts.membershipVnd());
        result.put("day_pass_vnd", amounts.dayPassVnd());
        result.put("repairs_vnd", amounts.repairsVnd());
        result.put("electricity_vnd", amounts.electricityVnd());
        result.put("water_vnd", amounts.waterVnd());
        result.put("payroll_vnd", amounts.payrollVnd());
        result.put("other_vnd", amounts.otherVnd());
        LocalDateTime now = access.now();
        BigDecimal revenue = amounts.membershipVnd().add(amounts.dayPassVnd());
        BigDecimal expense = amounts.repairsVnd().add(orZero(amounts.electricityVnd()))
                .add(orZero(amounts.waterVnd())).add(orZero(amounts.payrollVnd())).add(orZero(amounts.otherVnd()));
        result.put("month",month);
        result.put("revenue_vnd",revenue);
        result.put("expenses_vnd",expense);
        result.put("net_vnd",revenue.subtract(expense));
        result.put("monthly_cost_recorded",amounts.payrollVnd() != null);
        result.put("renewals_final",!now.isBefore(to.plusDays(3)));
        result.put("conversion_final",!now.isBefore(to.plusDays(30)));
        result.put("renewal_cohort",renewals.eligible());
        result.put("renewed",renewals.renewed());
        result.put("renewal_percent",ratio(renewals.renewed(), renewals.eligible()));
        result.put("conversion_cohort",conversions.eligible());
        result.put("converted",conversions.converted());
        result.put("conversion_percent",ratio(conversions.converted(), conversions.eligible()));
        result.put("unidentified_day_pass_bills",conversions.unidentifiedBills());
        return result;
    }

    public List<EquipmentSummary> equipment(SessionUser user) {
        access.manage(user);
        return equipmentQueries.equipmentQuantity(access.branch(user));
    }

    private RenewalStats renewals(long branch,LocalDateTime from,LocalDateTime to) {
        List<MembershipData> eligible = queries.renewalCandidates(branch,from,to);
        HashMap<Long, MembershipData> children = new HashMap<Long,MembershipData>();
        for(MembershipData child:queries.renewalChildren(branch))children.put(child.renewedFromId(),child);
        long count=eligible.stream().filter(previous->{
            MembershipData next = children.get(previous.id());
            return next!=null && next.memberId().equals(previous.memberId()) && next.planId().equals(previous.planId())
                    && next.paidAt().isBefore(MembershipLookup.renewalDeadline(previous.endsAt()));
        }).count();
        return new RenewalStats(eligible.size(), count);
    }

    private BigDecimal ratio(long count, long eligible) {
        if (eligible == 0) return null;
        return BigDecimal.valueOf(count).movePointRight(2)
                .divide(BigDecimal.valueOf(eligible), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal orZero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
