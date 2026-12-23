package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("membership_id") Long membershipId,
        @JsonProperty("day_pass_id") Long dayPassId,
        @JsonProperty("staff_id") Long staffId,
        @JsonProperty("nfc_uid") String nfcUid,
        @JsonProperty("checked_in_at") LocalDateTime checkedInAt,
        @JsonProperty("checked_out_at") LocalDateTime checkedOutAt
) implements CatalogResponse {}
