package vn.gymapp.backend.model.enums;

import java.time.LocalDateTime;

public enum LicenseStatus {
    SCHEDULED, ACTIVE, EXPIRED, REVOKED;

    public static LicenseStatus at(LocalDateTime starts, LocalDateTime expires, LocalDateTime revoked, LocalDateTime now) {
        if (revoked != null) return REVOKED;
        if (now.isBefore(starts)) return SCHEDULED;
        return now.isBefore(expires) ? ACTIVE : EXPIRED;
    }
}
