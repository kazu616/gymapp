package vn.gymapp.backend.controller.dto.response.attendance;

import vn.gymapp.backend.service.dto.attendance.ScanResult;

public record ScanResponse(
        String action,
        Long id,
        String message
) {
    public static ScanResponse from(ScanResult data) {
        if (data == null) return null;
        return new ScanResponse(
                data.action() == null ? null : data.action().name(),
                data.id(),
                data.message());
    }
}
