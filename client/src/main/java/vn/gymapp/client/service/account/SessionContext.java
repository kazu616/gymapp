package vn.gymapp.client.service.account;

import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.repository.http.ApiClient;

/** One authenticated user per running Swing client. Cookies stay in ApiClient. */
final class SessionContext {
    private volatile SessionUser currentUser;

    SessionUser currentUser() {
        return currentUser;
    }

    synchronized SessionUser save(SessionUser user) {
        currentUser = user;
        return user;
    }

    synchronized SessionUser changeBranch(SessionUser previous, SessionUser selected) {
        if (previous == null || previous != currentUser) {
            throw new IllegalStateException("Phiên đăng nhập đã thay đổi.");
        }
        return save(selected);
    }

    synchronized void clear() {
        currentUser = null;
    }
}
