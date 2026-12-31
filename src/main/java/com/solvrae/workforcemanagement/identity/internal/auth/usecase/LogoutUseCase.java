package com.solvrae.workforcemanagement.identity.internal.auth.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

@Component
@RequiredArgsConstructor
public class LogoutUseCase {
    private final UserRepository users;
    private final AuditTrail audit;

    @Transactional
    public void execute(UUID userId) {
        users.findForUpdateById(userId).ifPresent(user -> {
            user.clearSession();
            audit.record(userId, "LOGOUT", "app_user", userId);
        });
    }
}
