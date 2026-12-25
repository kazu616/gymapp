package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LicenseSaleResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("license_uuid") String licenseUuid,
        @JsonProperty("license_status") String licenseStatus,
        @JsonProperty("starts_at") LocalDateTime startsAt,
        @JsonProperty("expires_at") LocalDateTime expiresAt,
        @JsonProperty("amount_vnd") BigDecimal amountVnd,
        @JsonProperty("payment_method") String paymentMethod,
        @JsonProperty("paid_at") LocalDateTime paidAt,
        @JsonProperty("issued_at") LocalDateTime issuedAt,
        @JsonProperty("revoked_at") LocalDateTime revokedAt,
        @JsonProperty("revocation_note") String revocationNote,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("branch_name") String branchName
) implements CatalogResponse {}
