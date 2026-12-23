package vn.gymapp.backend.controller.dto.request.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import vn.gymapp.backend.service.dto.payment.PaymentCommand;

public record PaymentRequest(
        @JsonProperty("request_key") String requestKey,
        @JsonProperty("payment_method") String paymentMethod,
        String phone,
        @JsonProperty("plan_id") Long planId,
        @JsonProperty("member_id") Long memberId,
        @JsonProperty("renewed_from_id") Long renewedFromId,
        @JsonProperty("upgraded_from_id") Long upgradedFromId
) {
    public PaymentCommand toCommand() {
        return new PaymentCommand(
                requestKey,
                paymentMethod,
                phone,
                planId,
                memberId,
                renewedFromId,
                upgradedFromId);
    }
}
