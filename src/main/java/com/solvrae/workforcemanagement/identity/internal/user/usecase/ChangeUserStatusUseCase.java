package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.SessionTerminator;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserView;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

@Component
@RequiredArgsConstructor
public class ChangeUserStatusUseCase {
    private final UserGuard guard;
    private final SessionTerminator sessions;
    private final AuditTrail audit;

    @Transactional
    public void execute(AppPrincipal actor, UUID id, User.Status status) {
        User user = guard.manageable(actor, id);
        UserView before = UserView.from(user);
        user.setStatus(status);
        if (status == User.Status.DISABLED) {
            sessions.end(user);
        }
        audit.record(actor.userId(), "USER_STATUS_CHANGED", "app_user", id, before, UserView.from(user), null);
    }
}
