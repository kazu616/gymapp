package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CostDefaultsResponse(
        @JsonProperty("period_month") LocalDate periodMonth,
        @JsonProperty("payroll_vnd") BigDecimal payrollVnd) {}
