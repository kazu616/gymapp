package vn.gymapp.backend.service.dto.license;

import java.time.LocalDateTime;

public record LicenseData(
        String licenseUuid,
        Long tenantId,
        Long branchId,
        LocalDateTime startsAt,
        LocalDateTime expiresAt,
        LocalDateTime revokedAt,
        byte[] signedPayload
) {}
