package vn.gymapp.backend.service.dto.attendance;

import java.time.LocalDateTime;

public record VisitData(
        long id,
        Long dayPassId,
        LocalDateTime checkedInAt,
        LocalDateTime checkedOutAt
) {}
