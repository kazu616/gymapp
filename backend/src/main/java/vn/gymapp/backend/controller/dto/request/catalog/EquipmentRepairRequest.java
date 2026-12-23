package vn.gymapp.backend.controller.dto.request.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EquipmentRepairRequest(
        @JsonProperty("equipment_id") Long equipmentId,
        @JsonProperty("started_at") LocalDateTime startedAt,
        @JsonProperty("finished_at") LocalDateTime finishedAt,
        @JsonProperty("cost_vnd") BigDecimal costVnd,
        String note
) {}
