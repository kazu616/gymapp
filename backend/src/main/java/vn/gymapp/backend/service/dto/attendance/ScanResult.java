package vn.gymapp.backend.service.dto.attendance;

import vn.gymapp.backend.model.enums.ScanAction;

public record ScanResult(
        ScanAction action,
        Long id,
        String message
) {}
