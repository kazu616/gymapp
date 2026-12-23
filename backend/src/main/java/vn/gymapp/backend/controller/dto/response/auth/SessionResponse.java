package vn.gymapp.backend.controller.dto.response.auth;

import vn.gymapp.backend.model.SessionUser;

public record SessionResponse(
        long id,
        Long branchId,
        Long tenantId,
        String name,
        String role
) {
    public static SessionResponse from(SessionUser user) {
        return new SessionResponse(user.id(), user.branchId(), user.tenantId(), user.name(), user.role().name());
    }
}
