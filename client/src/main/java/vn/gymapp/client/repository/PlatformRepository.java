package vn.gymapp.client.repository;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.model.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.model.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.model.dto.response.common.SavedResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class PlatformRepository {
    private final ApiClient apiClient;

    public PlatformRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public SavedResponse createOwner(String tenantId, CreateAccountRequest request) throws IOException {
        String path = "platform/tenants/" + RequestPath.pathSegment(tenantId) + "/owner";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public SavedResponse createManager(String branchId, CreateAccountRequest request) throws IOException {
        String path = "platform/branches/" + RequestPath.pathSegment(branchId) + "/manager";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public SavedResponse issueLicense(String branchId, IssueLicenseRequest request) throws IOException {
        String path = "platform/branches/" + RequestPath.pathSegment(branchId) + "/licenses";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public void revokeLicense(String licenseId, RevokeLicenseRequest request) throws IOException {
        String path = "platform/licenses/" + RequestPath.pathSegment(licenseId) + "/revoke";
        apiClient.post(path, request, Void.class);
    }
}
