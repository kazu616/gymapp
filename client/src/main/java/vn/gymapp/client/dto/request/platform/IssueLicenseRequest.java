package vn.gymapp.client.dto.request.platform;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record IssueLicenseRequest(
        String startsAt,
        String expiresAt,
        BigDecimal amountVnd,
        String paymentMethod) {}
