package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record StaffAccountResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,
        String gender,
        String phone,
        String email,
        String address,
        String role,
        @JsonProperty("monthly_salary_vnd") BigDecimal monthlySalaryVnd,
        @JsonProperty("hired_on") LocalDate hiredOn,
        @JsonProperty("shift_starts_at") LocalTime shiftStartsAt,
        @JsonProperty("shift_ends_at") LocalTime shiftEndsAt,
        String username,
        @JsonProperty("is_active") Boolean isActive,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("managed_members") Long managedMembers,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("access_code") String accessCode
) implements CatalogResponse {}
