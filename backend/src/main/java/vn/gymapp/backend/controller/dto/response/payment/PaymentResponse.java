package vn.gymapp.backend.controller.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import vn.gymapp.backend.service.dto.payment.PaymentResult;

public record PaymentResponse(
        Long id,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("branch_id") Long branchId,
        @JsonProperty("member_id") Long memberId,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("plan_id") Long planId,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("previous_membership_id") Long previousMembershipId,
        String intent,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonInclude(JsonInclude.Include.NON_NULL) String provider,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("request_key") String requestKey,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("vnp_txn_ref") String vnpTxnRef,
        @JsonProperty("amount_vnd") BigDecimal amountVnd,
        @JsonProperty("credit_amount_vnd") BigDecimal creditAmountVnd,
        String status,
        @JsonProperty("provider_transaction_no") String providerTransactionNo,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("provider_response_code") String providerResponseCode,
        @JsonProperty("membership_id") Long membershipId,
        @JsonProperty("day_pass_id") Long dayPassId,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("expires_at") LocalDateTime expiresAt,
        @JsonProperty("settled_at") LocalDateTime settledAt,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("bank_qr") BankQrResponse bankQr,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("access_code") String accessCode,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("visit_on") LocalDate visitOn
) {
    public static PaymentResponse from(PaymentResult data) {
        if (data == null) return null;
        return new PaymentResponse(
                data.id(),
                data.branchId(),
                data.memberId(),
                data.planId(),
                data.previousMembershipId(),
                data.intent() == null ? null : data.intent().name(),
                data.paymentMethod() == null ? null : data.paymentMethod().name(),
                data.provider() == null ? null : data.provider().name(),
                data.requestKey(),
                data.vnpTxnRef(),
                data.amountVnd(),
                data.creditAmountVnd(),
                data.status() == null ? null : data.status().name(),
                data.providerTransactionNo(),
                data.providerResponseCode(),
                data.membershipId(),
                data.dayPassId(),
                data.createdAt(),
                data.expiresAt(),
                data.settledAt(),
                BankQrResponse.from(data.bankQr()),
                data.accessCode(),
                data.visitOn());
    }
}
