package vn.gymapp.backend.service.dto.license;

import java.math.BigDecimal;

public record IssueLicenseCommand(
        String startsAt,
        String expiresAt,
        BigDecimal amountVnd,
        String paymentMethod
) {}
