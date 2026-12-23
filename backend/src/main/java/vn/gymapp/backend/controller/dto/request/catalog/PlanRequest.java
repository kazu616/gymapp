package vn.gymapp.backend.controller.dto.request.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record PlanRequest(
        String code,
        String name,
        String kind,
        @JsonProperty("duration_value") Integer durationValue,
        @JsonProperty("duration_unit") String durationUnit,
        @JsonProperty("access_windows") String accessWindows,
        @JsonProperty("list_price_vnd") BigDecimal listPriceVnd,
        String description,
        @JsonProperty("is_active") Boolean isActive,
        @JsonProperty("service_ids") String serviceIds
) {}
