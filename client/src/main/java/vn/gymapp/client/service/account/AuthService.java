package vn.gymapp.client.service.account;

import java.io.IOException;
import vn.gymapp.client.model.SessionUser;

public interface AuthService {
    SessionUser login(String username, String password) throws IOException;

    SessionUser selectBranch(String branch) throws IOException;

    SessionUser currentUser();

    void clearSession();

    void logout() throws IOException;
}
