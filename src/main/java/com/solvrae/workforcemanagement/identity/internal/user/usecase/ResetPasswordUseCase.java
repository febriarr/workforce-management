package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.SessionTerminator;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

@Component
@RequiredArgsConstructor
public class ResetPasswordUseCase {
    private final UserGuard guard;
    private final PasswordEncoder encoder;
    private final SessionTerminator sessions;
    private final AuditTrail audit;

    @Transactional
    public void execute(AppPrincipal actor, UUID id, String temporaryPassword) {
        User user = guard.manageable(actor, id);
        PasswordPolicy.validate(temporaryPassword);
        user.changePassword(encoder.encode(temporaryPassword), true);
        sessions.end(user);
        audit.record(actor.userId(), "PASSWORD_RESET", "app_user", id);
    }
}
