package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MembershipResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("member_id") Long memberId,
        @JsonProperty("plan_id") Long planId,
        @JsonProperty("renewed_from_id") Long renewedFromId,
        @JsonProperty("starts_at") LocalDateTime startsAt,
        @JsonProperty("ends_at") LocalDateTime endsAt,
        @JsonProperty("paid_at") LocalDateTime paidAt,
        @JsonProperty("paid_amount_vnd") BigDecimal paidAmountVnd,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonProperty("voided_at") LocalDateTime voidedAt,
        @JsonProperty("void_reason") String voidReason,
        @JsonProperty("upgraded_from_id") Long upgradedFromId,
        @JsonProperty("credit_amount_vnd") BigDecimal creditAmountVnd,
        @JsonProperty("superseded_at") LocalDateTime supersededAt
) implements CatalogResponse {}
