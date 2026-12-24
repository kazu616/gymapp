package vn.gymapp.client.model.dto.response.attendance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record WorkAttendanceResponse(
        String month,
        String staffName,
        String accessCode,
        String shiftStartsAt,
        String shiftEndsAt,
        boolean checkedIn,
        List<ShiftResponse> records) {}
