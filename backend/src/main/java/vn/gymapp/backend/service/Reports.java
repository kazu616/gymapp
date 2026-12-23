package vn.gymapp.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import vn.gymapp.backend.data.Operations;
import vn.gymapp.backend.data.ReportQueries;
import vn.gymapp.backend.data.entity.Membership;

@Service
public class Reports {
    private final Access access;
    private final ReportQueries queries;
    private final Operations operations;

    public Reports(Access access,ReportQueries queries,Operations operations) {
        this.access=access;
        this.queries=queries;
        this.operations=operations;
    }

    public Map<String,Object> month(Access.User user,String month) {
        var period=YearMonth.parse(month);
        var from=period.atDay(1).atStartOfDay();
        var to=period.plusMonths(1).atDay(1).atStartOfDay();
        if(user.platform()) return queries.platform(from,to);
        access.manage(user);
        if(user.tenantAdmin()) {
            long tenant=access.tenant(user);
            if(user.branchId()!=null) {
                access.ownsBranch(user,user.branchId());
                return branchMonth(user.branchId(),month,from,to);
            }
            var branches=new ArrayList<Map<String,Object>>();
            for(var branch:operations.tenantBranches(tenant)) {
                var report=branchMonth(((Number)branch.get("id")).longValue(),month,from,to);
                report.put("branch_id",branch.get("id"));report.put("branch_name",branch.get("name"));branches.add(report);
            }
            var result=TenantReportTotals.combine(month,branches);
            result.put("tenant_name",operations.tenantName(tenant));
            result.put("renewals_final",!access.now().isBefore(to.plusDays(3)));
            result.put("conversion_final",!access.now().isBefore(to.plusDays(30)));
            return result;
        }
        return branchMonth(access.branch(user),month,from,to);
    }

    private Map<String,Object> branchMonth(long branch,String month,LocalDateTime from,LocalDateTime to) {
        var result=new LinkedHashMap<>(queries.amounts(branch,from,to));
        var renewals=renewals(branch,from,to);
        var conversions=queries.conversions(branch,from,to);
        var now=access.now();
        BigDecimal revenue=money(result,"membership_vnd").add(money(result,"day_pass_vnd"));
        BigDecimal expense=money(result,"repairs_vnd").add(money(result,"electricity_vnd")).add(money(result,"water_vnd"))
                .add(money(result,"payroll_vnd")).add(money(result,"other_vnd"));
        result.put("month",month);
        result.put("revenue_vnd",revenue);
        result.put("expenses_vnd",expense);
        result.put("net_vnd",revenue.subtract(expense));
        result.put("monthly_cost_recorded",result.get("payroll_vnd")!=null);
        result.put("renewals_final",!now.isBefore(to.plusDays(3)));
        result.put("conversion_final",!now.isBefore(to.plusDays(30)));
        result.put("renewal_cohort",renewals.get("eligible"));
        result.put("renewed",renewals.get("renewed"));
        result.put("renewal_percent",ratio(renewals,"renewed"));
        result.put("conversion_cohort",conversions.get("eligible"));
        result.put("converted",conversions.get("converted"));
        result.put("conversion_percent",ratio(conversions,"converted"));
        result.put("unidentified_day_pass_bills",conversions.get("unidentified_bills"));
        return result;
    }

    public List<Map<String,Object>> equipment(Access.User user) {
        access.manage(user);
        return operations.equipmentQuantity(access.branch(user));
    }

    private Map<String,Object> renewals(long branch,LocalDateTime from,LocalDateTime to) {
        var eligible=queries.renewalCandidates(branch,from,to);
        var children=new HashMap<Long,Membership>();
        for(var child:queries.renewalChildren(branch))children.put(child.renewedFromId,child);
        long count=eligible.stream().filter(previous->{
            var next=children.get(previous.id);
            return next!=null && next.memberId.equals(previous.memberId) && next.planId.equals(previous.planId)
                    && next.paidAt.isBefore(MemberSnapshot.renewalDeadline(previous.endsAt));
        }).count();
        return Map.of("eligible",(long)eligible.size(),"renewed",count);
    }

    private BigDecimal ratio(Map<String,Object> result,String numerator) {
        var eligible=money(result,"eligible");
        return eligible.signum()==0?null:money(result,numerator).movePointRight(2).divide(eligible,2,RoundingMode.HALF_UP);
    }

    private BigDecimal money(Map<String,Object> row,String key) {
        var value=row.get(key);
        return value==null?BigDecimal.ZERO:new BigDecimal(value.toString());
    }
}
