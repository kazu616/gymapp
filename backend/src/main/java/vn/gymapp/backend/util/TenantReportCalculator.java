package vn.gymapp.backend.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TenantReportCalculator {
    private TenantReportCalculator() {}

    public static Map<String,Object> combine(String month,List<Map<String,Object>> branches) {
        LinkedHashMap<String, Object> result = new LinkedHashMap<String,Object>();
        result.put("month",month);result.put("branch_count",branches.size());
        result.put("report_scope","TENANT");result.put("branches",branches);
        for(String key:List.of("membership_vnd","day_pass_vnd","repairs_vnd","electricity_vnd","water_vnd",
                "payroll_vnd","other_vnd","revenue_vnd","expenses_vnd"))
            result.put(key,branches.stream().map(row->amount(row,key)).reduce(BigDecimal.ZERO,BigDecimal::add));
        result.put("net_vnd",amount(result,"revenue_vnd").subtract(amount(result,"expenses_vnd")));
        for(String key:List.of("renewal_cohort","renewed","conversion_cohort","converted","unidentified_day_pass_bills"))
            result.put(key,branches.stream().mapToLong(row->amount(row,key).longValueExact()).sum());
        long missing=branches.stream().filter(row->!Boolean.TRUE.equals(row.get("monthly_cost_recorded"))).count();
        result.put("missing_cost_branches",missing);
        result.put("monthly_cost_recorded",!branches.isEmpty() && missing==0);
        result.put("renewal_percent",ratio(result,"renewed","renewal_cohort"));
        result.put("conversion_percent",ratio(result,"converted","conversion_cohort"));
        return result;
    }

    private static BigDecimal ratio(Map<String,Object> row,String numerator,String denominator) {
        BigDecimal total = amount(row,denominator);
        return total.signum()==0?null:amount(row,numerator).movePointRight(2).divide(total,2,RoundingMode.HALF_UP);
    }
    private static BigDecimal amount(Map<String,Object> row,String key) {
        return row.get(key)==null?BigDecimal.ZERO:new BigDecimal(row.get(key).toString());
    }
}
