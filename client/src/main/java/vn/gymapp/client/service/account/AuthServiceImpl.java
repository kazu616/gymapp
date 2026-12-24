package vn.gymapp.client.service.account;

import java.io.IOException;
import java.util.Objects;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.model.dto.request.auth.BranchSelectionRequest;
import vn.gymapp.client.model.dto.request.auth.LoginRequest;
import vn.gymapp.client.model.dto.response.auth.SessionResponse;
import vn.gymapp.client.repository.AuthRepository;

public final class AuthServiceImpl implements AuthService {
    private final SessionContext session = new SessionContext();
    private final AuthRepository repository;

    public AuthServiceImpl(AuthRepository repository) {
        this.repository = repository;
    }

    @Override
    public SessionUser login(String username, String password) throws IOException {
        LoginRequest request = new LoginRequest(username, password);
        SessionResponse response = repository.login(request);
        return session.save(convertSessionToUser(response));
    }

    private SessionUser convertSessionToUser(SessionResponse response) {
        return new SessionUser(response.name(), response.role(),
                Objects.toString(response.branchId(), ""), Objects.toString(response.tenantId(), ""));
    }

    @Override
    public SessionUser selectBranch(String branch) throws IOException {
        SessionUser previous = session.currentUser();
        Long branchId = null;
        if (!branch.isBlank()) {
            branchId = Long.valueOf(branch);
        }
        BranchSelectionRequest request = new BranchSelectionRequest(branchId);
        SessionResponse response = repository.selectBranch(request);
        return session.changeBranch(previous, convertSessionToUser(response));
    }

    @Override
    public SessionUser currentUser() {
        return session.currentUser();
    }

    @Override
    public void clearSession() {
        session.clear();
        repository.clearSession();
    }

    @Override
    public void logout() throws IOException {
        try {
            repository.logout();
        } finally {
            clearSession();
        }
    }
}
