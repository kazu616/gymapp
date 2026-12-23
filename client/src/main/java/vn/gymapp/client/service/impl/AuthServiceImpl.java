package vn.gymapp.client.service.impl;

import java.io.IOException;
import java.util.Objects;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.request.auth.BranchSelectionRequest;
import vn.gymapp.client.dto.request.auth.LoginRequest;
import vn.gymapp.client.dto.response.auth.SessionResponse;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.service.AuthService;

public final class AuthServiceImpl implements AuthService {
    private final GymApi gymApi;

    public AuthServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public SessionUser login(String username, String password) throws IOException {
        LoginRequest request = new LoginRequest(username, password);
        SessionResponse response = gymApi.login(request);
        return convertSessionToUser(response);
    }

    private SessionUser convertSessionToUser(SessionResponse session) {
        return new SessionUser(session.name(), session.role(),
                Objects.toString(session.branchId(), ""), Objects.toString(session.tenantId(), ""));
    }

    @Override
    public SessionUser selectBranch(String branch) throws IOException {
        Long branchId = null;
        if (!branch.isBlank()) {
            branchId = Long.valueOf(branch);
        }
        BranchSelectionRequest request = new BranchSelectionRequest(branchId);
        SessionResponse response = gymApi.selectBranch(request);
        return convertSessionToUser(response);
    }

    @Override
    public void logout() throws IOException {
        gymApi.logout();
    }
}
