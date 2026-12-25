package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MemberResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("coach_staff_id") Long coachStaffId,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,
        String gender,
        @JsonProperty("phone_e164") String phoneE164,
        @JsonInclude(JsonInclude.Include.NON_NULL) String cccd,
        String email,
        String address,
        String note,
        @JsonProperty("is_active") Boolean isActive,
        @JsonProperty("plan_name") String planName,
        @JsonProperty("plan_starts_at") LocalDateTime planStartsAt,
        @JsonProperty("plan_ends_at") LocalDateTime planEndsAt,
        @JsonProperty("membership_status") String membershipStatus,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("access_code") String accessCode,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("coach_staff_name") String coachStaffName,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("membership_history") List<MembershipHistoryResponse> membershipHistory,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("plan_services") List<GymServiceResponse> planServices,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("current_membership_id") Long currentMembershipId,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("plan_id") Long planId,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("plan_active") Boolean planActive,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("package_value_vnd") BigDecimal packageValueVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("current_plan_price_vnd") BigDecimal currentPlanPriceVnd,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("has_renewal") Integer hasRenewal,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("can_renew") Boolean canRenew,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("can_buy") Boolean canBuy,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("can_upgrade") Boolean canUpgrade
) implements CatalogResponse {}
