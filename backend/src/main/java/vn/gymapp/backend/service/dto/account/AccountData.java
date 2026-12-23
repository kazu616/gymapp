package vn.gymapp.backend.service.dto.account;

import java.time.LocalTime;
import vn.gymapp.backend.model.enums.StaffRole;

public record AccountData(
        Long id,
        Long branchId,
        Long tenantId,
        String fullName,
        StaffRole role,
        @com.fasterxml.jackson.annotation.JsonIgnore String passwordHash,
        LocalTime shiftStartsAt,
        LocalTime shiftEndsAt
) {
    @Override
    public String toString() {
        return "AccountData[id=" + id + ", role=" + role + "]";
    }
}
