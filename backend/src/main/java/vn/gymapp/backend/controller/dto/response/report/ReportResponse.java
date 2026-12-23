package vn.gymapp.backend.controller.dto.response.report;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

public record ReportResponse(
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("license_sales") Long licenseSales,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("license_revenue_vnd") BigDecimal licenseRevenueVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) String month,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("branch_count") Long branchCount,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("report_scope") String reportScope,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("tenant_name") String tenantName,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("branch_id") Long branchId,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("branch_name") String branchName,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<ReportResponse> branches,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("missing_cost_branches") Long missingCostBranches,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("monthly_cost_recorded") Boolean monthlyCostRecorded,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("renewals_final") Boolean renewalsFinal,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("conversion_final") Boolean conversionFinal,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("renewal_cohort") Long renewalCohort,
        @JsonInclude(JsonInclude.Include.NON_NULL) Long renewed,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("renewal_percent") BigDecimal renewalPercent,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("conversion_cohort") Long conversionCohort,
        @JsonInclude(JsonInclude.Include.NON_NULL) Long converted,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("conversion_percent") BigDecimal conversionPercent,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("unidentified_day_pass_bills") Long unidentifiedDayPassBills,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("membership_vnd") BigDecimal membershipVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("day_pass_vnd") BigDecimal dayPassVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("repairs_vnd") BigDecimal repairsVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("electricity_vnd") BigDecimal electricityVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("water_vnd") BigDecimal waterVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("payroll_vnd") BigDecimal payrollVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("other_vnd") BigDecimal otherVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("revenue_vnd") BigDecimal revenueVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("expenses_vnd") BigDecimal expensesVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("net_vnd") BigDecimal netVnd
) {}
