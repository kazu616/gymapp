package vn.gymapp.backend.service.dto.report;

import java.math.BigDecimal;

public record LicenseRevenue(
        long sales,
        BigDecimal revenueVnd
) {}
