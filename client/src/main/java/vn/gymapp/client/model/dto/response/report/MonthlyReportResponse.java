package vn.gymapp.client.model.dto.response.report;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MonthlyReportResponse(
        String month,
        String reportScope,
        String tenantName,
        Integer branchCount,
        Integer missingCostBranches,
        List<MonthlyReportResponse> branches,
        Long branchId,
        String branchName,
        Long licenseSales,
        BigDecimal licenseRevenueVnd,
        BigDecimal membershipVnd,
        BigDecimal dayPassVnd,
        BigDecimal repairsVnd,
        BigDecimal electricityVnd,
        BigDecimal waterVnd,
        BigDecimal payrollVnd,
        BigDecimal otherVnd,
        BigDecimal revenueVnd,
        BigDecimal expensesVnd,
        BigDecimal netVnd,
        Boolean monthlyCostRecorded,
        Boolean renewalsFinal,
        Boolean conversionFinal,
        Long renewalCohort,
        Long renewed,
        BigDecimal renewalPercent,
        Long conversionCohort,
        Long converted,
        BigDecimal conversionPercent,
        Long unidentifiedDayPassBills) {}
