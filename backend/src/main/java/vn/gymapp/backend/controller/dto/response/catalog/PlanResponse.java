package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

public record PlanResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        String code,
        String name,
        String kind,
        @JsonProperty("duration_value") Integer durationValue,
        @JsonProperty("duration_unit") String durationUnit,
        @JsonProperty("access_windows") String accessWindows,
        @JsonProperty("list_price_vnd") BigDecimal listPriceVnd,
        String description,
        @JsonProperty("is_active") Boolean isActive,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("service_ids") String serviceIds,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<GymServiceResponse> services
) implements CatalogResponse {}
