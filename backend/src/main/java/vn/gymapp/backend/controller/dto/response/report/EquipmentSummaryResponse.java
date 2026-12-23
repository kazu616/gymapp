package vn.gymapp.backend.controller.dto.response.report;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import vn.gymapp.backend.service.dto.report.EquipmentSummary;

public record EquipmentSummaryResponse(
        String name,
        @JsonProperty("model_name") String modelName,
        String status,
        Long quantity,
        @JsonProperty("total_vnd") BigDecimal totalVnd
) {
    public static EquipmentSummaryResponse from(EquipmentSummary data) {
        if (data == null) return null;
        return new EquipmentSummaryResponse(
                data.name(),
                data.modelName(),
                data.status(),
                data.quantity(),
                data.totalVnd());
    }
}
