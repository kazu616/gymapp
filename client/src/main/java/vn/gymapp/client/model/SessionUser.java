package vn.gymapp.client.model;

import vn.gymapp.client.model.enums.StaffRole;

public record SessionUser(String name, StaffRole role, String branchId, String tenantId) {
    public boolean platform() { return role == StaffRole.PLATFORM_ADMIN; }
    public boolean tenantAdmin() { return role == StaffRole.TENANT_ADMIN; }
    public boolean manager() { return role == StaffRole.BRANCH_ADMIN || tenantAdmin(); }
    public boolean attendant() { return role == StaffRole.ATTENDANT; }
    public boolean coach() { return role == StaffRole.PT; }
}
