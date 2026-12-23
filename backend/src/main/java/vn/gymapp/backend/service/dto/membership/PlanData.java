package vn.gymapp.backend.service.dto.membership;

import java.math.BigDecimal;

public record PlanData(
        Long id,
        String name,
        Boolean isActive,
        BigDecimal listPriceVnd
) {}
