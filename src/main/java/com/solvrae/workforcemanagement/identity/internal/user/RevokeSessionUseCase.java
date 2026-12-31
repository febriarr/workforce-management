package com.solvrae.workforcemanagement.identity.internal.user;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.SessionTerminator;

/** Dipakai saat session tertinggal di device yang tidak bisa dipakai lagi. */
@Component
@RequiredArgsConstructor
public class RevokeSessionUseCase {
    private final UserGuard guard;
    private final SessionTerminator sessions;
    private final AuditTrail audit;

    @Transactional
    public void execute(AppPrincipal actor, UUID id) {
        sessions.end(guard.manageable(actor, id));
        audit.record(actor.userId(), "SESSION_REVOKED", "app_user", id);
    }
}
