package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.Emails;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserView;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

@Component
@RequiredArgsConstructor
public class UpdateUserUseCase {
    public record Command(String email, String fullName) {
    }

    private final UserRepository users;
    private final UserGuard guard;
    private final AuditTrail audit;

    @Transactional
    public UserView execute(AppPrincipal actor, UUID id, Command command) {
        User user = guard.manageable(actor, id);
        String normalized = Emails.normalize(command.email());
        if (normalized != null && users.existsByEmailIgnoreCaseAndIdNot(normalized, id)) {
            throw new ConflictException("Email already used");
        }
        UserView before = UserView.from(user);
        user.updateProfile(normalized, command.fullName());
        UserView after = UserView.from(user);
        audit.record(actor.userId(), "USER_UPDATED", "app_user", id, before, after, null);
        return after;
    }
}
