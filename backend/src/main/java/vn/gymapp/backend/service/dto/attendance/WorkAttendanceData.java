package vn.gymapp.backend.service.dto.attendance;

import java.time.LocalTime;
import java.util.List;

public record WorkAttendanceData(
        String month,
        String staffName,
        String accessCode,
        LocalTime shiftStartsAt,
        LocalTime shiftEndsAt,
        Boolean checkedIn,
        List<WorkRecord> records
) {}
