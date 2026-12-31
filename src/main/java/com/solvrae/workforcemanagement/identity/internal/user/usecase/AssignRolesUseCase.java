package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserView;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

@Component
@RequiredArgsConstructor
public class AssignRolesUseCase {
    private final UserGuard guard;
    private final AuditTrail audit;

    @Transactional
    public UserView execute(AppPrincipal actor, UUID id, Set<UUID> roleIds) {
        User user = guard.manageable(actor, id);
        Set<Role> assigned = guard.resolveRoles(roleIds);
        guard.requireAllowed(actor, id, assigned);
        UserView before = UserView.from(user);
        user.replaceRoles(assigned);
        UserView after = UserView.from(user);
        audit.record(actor.userId(), "USER_ROLES_CHANGED", "app_user", id, before, after, null);
        return after;
    }
}
