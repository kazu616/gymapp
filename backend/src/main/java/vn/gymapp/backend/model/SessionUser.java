package vn.gymapp.backend.model;

import vn.gymapp.backend.model.enums.StaffRole;

public record SessionUser(long id, Long branchId, Long tenantId, String name, StaffRole role) {
    public boolean platform() {
        return role == StaffRole.PLATFORM_ADMIN;
    }

    public boolean manager() {
        return role == StaffRole.BRANCH_ADMIN || tenantAdmin();
    }

    public boolean tenantAdmin() {
        return role == StaffRole.TENANT_ADMIN;
    }

    public boolean coach() {
        return role == StaffRole.PT;
    }
}
