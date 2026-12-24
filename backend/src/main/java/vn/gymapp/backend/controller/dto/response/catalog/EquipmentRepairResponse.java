package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EquipmentRepairResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("equipment_id") Long equipmentId,
        @JsonProperty("asset_code") String assetCode,
        @JsonProperty("equipment_name") String equipmentName,
        @JsonProperty("started_at") LocalDateTime startedAt,
        @JsonProperty("finished_at") LocalDateTime finishedAt,
        @JsonProperty("cost_vnd") BigDecimal costVnd,
        String note
) implements CatalogResponse {}
