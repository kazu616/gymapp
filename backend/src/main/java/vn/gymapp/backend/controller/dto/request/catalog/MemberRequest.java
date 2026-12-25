package vn.gymapp.backend.controller.dto.request.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public record MemberRequest(
        @JsonProperty("coach_staff_id") Long coachStaffId,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,
        String gender,
        @JsonProperty("phone_e164") String phoneE164,
        String cccd,
        String email,
        String address,
        String note,
        @JsonProperty("is_active") Boolean isActive
) {}
