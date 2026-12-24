package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record DayPassResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("plan_id") Long planId,
        @JsonProperty("nfc_uid") String nfcUid,
        @JsonProperty("plan_code") String planCode,
        @JsonProperty("plan_name") String planName,
        @JsonProperty("visit_on") LocalDate visitOn,
        @JsonProperty("paid_at") LocalDateTime paidAt,
        @JsonProperty("paid_amount_vnd") BigDecimal paidAmountVnd,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonProperty("voided_at") LocalDateTime voidedAt,
        @JsonProperty("void_reason") String voidReason
) implements CatalogResponse {}
