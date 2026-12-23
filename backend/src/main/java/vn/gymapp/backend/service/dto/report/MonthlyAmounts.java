package vn.gymapp.backend.service.dto.report;

import java.math.BigDecimal;

public record MonthlyAmounts(
        BigDecimal membershipVnd,
        BigDecimal dayPassVnd,
        BigDecimal repairsVnd,
        BigDecimal electricityVnd,
        BigDecimal waterVnd,
        BigDecimal payrollVnd,
        BigDecimal otherVnd
) {}
