package vn.gymapp.backend.controller.dto.response.attendance;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import vn.gymapp.backend.service.dto.attendance.WorkRecord;

public record WorkRecordResponse(
        Long id,
        @JsonProperty("checked_in_at") LocalDateTime checkedInAt,
        @JsonProperty("checked_out_at") LocalDateTime checkedOutAt
) {
    public static WorkRecordResponse from(WorkRecord data) {
        if (data == null) return null;
        return new WorkRecordResponse(
                data.id(),
                data.checkedInAt(),
                data.checkedOutAt());
    }
}
