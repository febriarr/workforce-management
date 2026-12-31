package com.solvrae.workforcemanagement.identity.internal.security;

import lombok.RequiredArgsConstructor;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;

@Component
@RequiredArgsConstructor
public class SessionTerminator {
    private final FindByIndexNameSessionRepository<? extends Session> sessions;

    public boolean hasLiveSession(User user) {
        if (user.getActiveSessionId() == null) {
            return false;
        }
        Session active = sessions.findById(user.getActiveSessionId());
        return active != null && !active.isExpired();
    }

    public void end(User user) {
        if (user.getActiveSessionId() != null) {
            sessions.deleteById(user.getActiveSessionId());
        }
        user.clearSession();
    }
}
