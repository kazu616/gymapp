package vn.gymapp.client.model.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import vn.gymapp.client.model.enums.PaymentIntent;
import vn.gymapp.client.model.enums.PaymentMethod;
import vn.gymapp.client.model.enums.PaymentProvider;
import vn.gymapp.client.model.enums.PaymentStatus;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentResponse(
        long id,
        PaymentIntent intent,
        Long memberId,
        Long planId,
        Long membershipId,
        Long dayPassId,
        PaymentProvider provider,
        PaymentMethod paymentMethod,
        BigDecimal amountVnd,
        BigDecimal creditAmountVnd,
        PaymentStatus status,
        String createdAt,
        String expiresAt,
        String settledAt,
        String providerTransactionNo,
        BankQrResponse bankQr,
        String accessCode,
        String visitOn) {
    @JsonProperty("order_code")
    public String orderCode() {
        return "GYM" + id;
    }

    @JsonProperty("member_code")
    public String memberCode() {
        return memberId == null ? accessCode : memberId.toString();
    }
}
