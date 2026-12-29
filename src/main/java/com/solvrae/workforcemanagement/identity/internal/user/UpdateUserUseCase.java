package com.solvrae.workforcemanagement.identity.internal.user;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.domain.User;
import com.solvrae.workforcemanagement.identity.internal.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@Component
@RequiredArgsConstructor
public class UpdateUserUseCase {
    private final UserRepository users;
    private final UserGuard guard;
    private final AuditTrail audit;

    @Transactional
    public UserView execute(AppPrincipal actor, UUID id, String email, String fullName) {
        User user = guard.manageable(actor, id);
        String normalized = Emails.normalize(email);
        if (normalized != null && users.existsByEmailIgnoreCaseAndIdNot(normalized, id)) {
            throw new ConflictException("Email already used");
        }
        UserView before = UserView.from(user);
        user.updateProfile(normalized, fullName);
        UserView after = UserView.from(user);
        audit.record(actor.userId(), "USER_UPDATED", "app_user", id, before, after, null);
        return after;
    }
}
