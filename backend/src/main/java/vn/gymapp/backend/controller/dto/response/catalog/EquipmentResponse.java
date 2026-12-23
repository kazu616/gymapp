package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EquipmentResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("asset_code") String assetCode,
        String name,
        @JsonProperty("model_name") String modelName,
        String status,
        @JsonProperty("unit_price_vnd") BigDecimal unitPriceVnd,
        @JsonProperty("purchased_on") LocalDate purchasedOn,
        String note
) implements CatalogResponse {}
