package vn.gymapp.backend.controller.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.account.AccessService;

@Component
public class CurrentSession {
    private static final String PRINCIPAL = "gym.user.id";
    private static final String SELECTED_BRANCH = "gym.branch.id";

    private final AccessService access;

    public CurrentSession(AccessService access) {
        this.access = access;
    }

    public SessionUser current(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Long userId = readId(session, PRINCIPAL);
        Long branchId = readId(session, SELECTED_BRANCH);
        return access.current(userId, branchId);
    }

    public void start(HttpServletRequest request, SessionUser user) {
        end(request);
        HttpSession session = request.getSession(true);
        session.setAttribute(PRINCIPAL, user.id());
    }

    public SessionUser selectBranch(HttpServletRequest request, Long branchId) {
        HttpSession session = request.getSession(false);
        SessionUser principal = access.current(readId(session, PRINCIPAL));
        SessionUser selectedUser = access.selectBranch(principal, branchId);
        if (selectedUser.branchId() == null) {
            session.removeAttribute(SELECTED_BRANCH);
        } else {
            session.setAttribute(SELECTED_BRANCH, selectedUser.branchId());
        }
        return selectedUser;
    }

    public void end(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private Long readId(HttpSession session, String attribute) {
        if (session == null) return null;
        return (Long) session.getAttribute(attribute);
    }
}
