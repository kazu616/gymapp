package vn.gymapp.client.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentResponse(
        long id,
        String intent,
        Long memberId,
        Long planId,
        Long membershipId,
        Long dayPassId,
        String provider,
        String paymentMethod,
        BigDecimal amountVnd,
        BigDecimal creditAmountVnd,
        String status,
        String createdAt,
        String expiresAt,
        String settledAt,
        String providerTransactionNo,
        BankQrResponse bankQr,
        String accessCode,
        String visitOn) {}
