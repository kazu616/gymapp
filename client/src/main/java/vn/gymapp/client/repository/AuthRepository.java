package vn.gymapp.client.repository;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.auth.BranchSelectionRequest;
import vn.gymapp.client.model.dto.request.auth.LoginRequest;
import vn.gymapp.client.model.dto.response.auth.SessionResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class AuthRepository {
    private final ApiClient apiClient;

    public AuthRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public SessionResponse login(LoginRequest request) throws IOException {
        String path = "session";
        return apiClient.post(path, request, SessionResponse.class);
    }

    public SessionResponse selectBranch(BranchSelectionRequest request) throws IOException {
        String path = "session/branch";
        return apiClient.post(path, request, SessionResponse.class);
    }

    public void logout() throws IOException {
        apiClient.delete("session");
    }

    public void clearSession() {
        apiClient.clearSession();
    }
}
