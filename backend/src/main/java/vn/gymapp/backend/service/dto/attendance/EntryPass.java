package vn.gymapp.backend.service.dto.attendance;

public record EntryPass(
        long id,
        String accessWindows,
        boolean used
) {}
