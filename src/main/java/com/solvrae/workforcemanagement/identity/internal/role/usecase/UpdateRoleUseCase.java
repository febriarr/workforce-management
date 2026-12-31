package com.solvrae.workforcemanagement.identity.internal.role.usecase;

import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.AccessForbiddenException;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.role.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.role.query.RoleView;
import com.solvrae.workforcemanagement.identity.internal.role.service.RoleRules;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

/** Permission role ADMIN boleh diubah, SUPER_ADMIN tidak. */
@Component
@RequiredArgsConstructor
public class UpdateRoleUseCase {
    public record Command(String name, String description, Set<String> permissionCodes) {
    }

    private final RoleRepository roles;
    private final RoleRules rules;
    private final AuditTrail audit;

    @Transactional
    public RoleView execute(AppPrincipal actor, UUID id, Command command) {
        rules.requireSuperAdmin(actor);
        Role role = roles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role " + id));
        if (Role.SUPER_ADMIN.equals(role.getCode())) {
            throw new AccessForbiddenException("SUPER_ADMIN role is immutable");
        }
        RoleView before = RoleView.from(role);
        role.update(command.name(), command.description(), rules.resolve(command.permissionCodes()));
        RoleView after = RoleView.from(role);
        audit.record(actor.userId(), "ROLE_UPDATED", "role", id, before, after, null);
        return after;
    }
}
