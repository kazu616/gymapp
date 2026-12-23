package vn.gymapp.client.service;

import java.io.IOException;
import vn.gymapp.client.model.SessionUser;

public interface AuthService {
    SessionUser login(String username, String password) throws IOException;

    SessionUser selectBranch(String branch) throws IOException;

    void logout() throws IOException;
}
