package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.Emails;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserView;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

@Component
@RequiredArgsConstructor
public class CreateUserUseCase {
    public record Command(String loginId, String email, String fullName, String password, UUID employeeId,
            Set<UUID> roleIds) {
        @Override
        public String toString() {
            return "Command[***]";
        }
    }

    private final UserRepository users;
    private final UserGuard guard;
    private final PasswordEncoder encoder;
    private final AuditTrail audit;

    @Transactional
    public UserView execute(AppPrincipal actor, Command command) {
        String normalizedLogin = command.loginId().trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = Emails.normalize(command.email());
        Set<Role> assigned = guard.resolveRoles(command.roleIds());
        guard.requireAllowed(actor, null, assigned);
        PasswordPolicy.validate(command.password());
        if (users.existsByLoginId(normalizedLogin)
                || (normalizedEmail != null && users.existsByEmailIgnoreCase(normalizedEmail))) {
            throw new ConflictException("Login id or email already used");
        }
        User user = users.save(new User(normalizedLogin, normalizedEmail, command.fullName(),
                encoder.encode(command.password()), command.employeeId(), assigned));
        UserView view = UserView.from(user);
        audit.record(actor.userId(), "USER_CREATED", "app_user", user.getId(), null, view, null);
        return view;
    }
}
