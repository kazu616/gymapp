package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.gymapp.backend.service.dto.membership.MembershipHistoryItem;

public record MembershipHistoryResponse(
        Long id,
        @JsonProperty("plan_name") String planName,
        @JsonProperty("starts_at") LocalDateTime startsAt,
        @JsonProperty("ends_at") LocalDateTime endsAt,
        @JsonProperty("paid_at") LocalDateTime paidAt,
        @JsonProperty("paid_amount_vnd") BigDecimal paidAmountVnd,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonProperty("renewed_from_id") Long renewedFromId,
        @JsonProperty("voided_at") LocalDateTime voidedAt,
        @JsonProperty("upgraded_from_id") Long upgradedFromId,
        @JsonProperty("credit_amount_vnd") BigDecimal creditAmountVnd,
        @JsonProperty("superseded_at") LocalDateTime supersededAt
) {
    public static MembershipHistoryResponse from(MembershipHistoryItem data) {
        if (data == null) return null;
        return new MembershipHistoryResponse(
                data.id(),
                data.planName(),
                data.startsAt(),
                data.endsAt(),
                data.paidAt(),
                data.paidAmountVnd(),
                data.paymentMethod() == null ? null : data.paymentMethod().name(),
                data.renewedFromId(),
                data.voidedAt(),
                data.upgradedFromId(),
                data.creditAmountVnd(),
                data.supersededAt());
    }
}
