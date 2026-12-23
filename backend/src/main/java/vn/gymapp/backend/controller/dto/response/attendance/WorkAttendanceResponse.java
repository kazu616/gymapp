package vn.gymapp.backend.controller.dto.response.attendance;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalTime;
import java.util.List;
import vn.gymapp.backend.service.dto.attendance.WorkAttendanceData;

public record WorkAttendanceResponse(
        String month,
        @JsonProperty("staff_name") String staffName,
        @JsonProperty("access_code") String accessCode,
        @JsonProperty("shift_starts_at") LocalTime shiftStartsAt,
        @JsonProperty("shift_ends_at") LocalTime shiftEndsAt,
        @JsonProperty("checked_in") Boolean checkedIn,
        List<WorkRecordResponse> records
) {
    public static WorkAttendanceResponse from(WorkAttendanceData data) {
        if (data == null) return null;
        return new WorkAttendanceResponse(
                data.month(),
                data.staffName(),
                data.accessCode(),
                data.shiftStartsAt(),
                data.shiftEndsAt(),
                data.checkedIn(),
                data.records().stream().map(WorkRecordResponse::from).toList());
    }
}
