package vn.gymapp.backend.service.dto.report;

import java.math.BigDecimal;

public record EquipmentSummary(
        String name,
        String modelName,
        String status,
        Long quantity,
        BigDecimal totalVnd
) {}
