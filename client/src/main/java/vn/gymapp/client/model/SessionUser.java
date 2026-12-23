package vn.gymapp.client.model;

public record SessionUser(String name, String role, String branchId, String tenantId) {
    public boolean platform() { return "PLATFORM_ADMIN".equals(role); }
    public boolean tenantAdmin() { return "TENANT_ADMIN".equals(role); }
    public boolean manager() { return "BRANCH_ADMIN".equals(role) || tenantAdmin(); }
    public boolean attendant() { return "ATTENDANT".equals(role); }
    public boolean coach() { return "PT".equals(role); }
}
