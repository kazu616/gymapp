package vn.gymapp.backend.service.dto.attendance;

import java.time.LocalDateTime;

public record WorkRecord(
        Long id,
        LocalDateTime checkedInAt,
        LocalDateTime checkedOutAt
) {}
