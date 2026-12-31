package com.solvrae.workforcemanagement.identity.internal.user;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.auth.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.domain.User;
import com.solvrae.workforcemanagement.identity.internal.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@Component
@RequiredArgsConstructor
public class CreateUserUseCase {
    private final UserRepository users;
    private final UserGuard guard;
    private final PasswordEncoder encoder;
    private final AuditTrail audit;

    @Transactional
    public UserView execute(AppPrincipal actor, String loginId, String email, String fullName, String password,
            UUID employeeId, Set<UUID> roleIds) {
        String normalizedLogin = loginId.trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = Emails.normalize(email);
        Set<Role> assigned = guard.resolveRoles(roleIds);
        guard.requireAllowed(actor, null, assigned);
        PasswordPolicy.validate(password);
        if (users.existsByLoginId(normalizedLogin)
                || (normalizedEmail != null && users.existsByEmailIgnoreCase(normalizedEmail))) {
            throw new ConflictException("Login id or email already used");
        }
        User user = users.save(new User(normalizedLogin, normalizedEmail, fullName, encoder.encode(password),
                employeeId, assigned));
        UserView view = UserView.from(user);
        audit.record(actor.userId(), "USER_CREATED", "app_user", user.getId(), null, view, null);
        return view;
    }
}
