package vn.gymapp.client.model.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record CostDefaultsResponse(
        @JsonProperty("period_month") String periodMonth,
        @JsonProperty("payroll_vnd") BigDecimal payrollVnd) {}
