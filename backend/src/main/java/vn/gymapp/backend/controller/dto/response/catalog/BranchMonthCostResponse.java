package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BranchMonthCostResponse(
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("period_month") LocalDate periodMonth,
        @JsonProperty("electricity_kwh") BigDecimal electricityKwh,
        @JsonProperty("electricity_rate_vnd") BigDecimal electricityRateVnd,
        @JsonProperty("water_m3") BigDecimal waterM3,
        @JsonProperty("water_rate_vnd") BigDecimal waterRateVnd,
        @JsonProperty("payroll_vnd") BigDecimal payrollVnd,
        @JsonProperty("other_operating_vnd") BigDecimal otherOperatingVnd,
        String note
) implements CatalogResponse {}
