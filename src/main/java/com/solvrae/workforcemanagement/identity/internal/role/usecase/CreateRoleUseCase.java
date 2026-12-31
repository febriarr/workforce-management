package com.solvrae.workforcemanagement.identity.internal.role.usecase;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.role.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.role.query.RoleView;
import com.solvrae.workforcemanagement.identity.internal.role.service.RoleRules;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@Component
@RequiredArgsConstructor
public class CreateRoleUseCase {
    public record Command(String code, String name, String description, Set<String> permissionCodes) {
    }

    private final RoleRepository roles;
    private final RoleRules rules;
    private final AuditTrail audit;

    @Transactional
    public RoleView execute(AppPrincipal actor, Command command) {
        rules.requireSuperAdmin(actor);
        if (roles.existsByCode(command.code())) {
            throw new ConflictException("Role already exists: " + command.code());
        }
        Role role = new Role(command.code(), command.name(), command.description());
        role.update(command.name(), command.description(), rules.resolve(command.permissionCodes()));
        roles.save(role);
        RoleView view = RoleView.from(role);
        audit.record(actor.userId(), "ROLE_CREATED", "role", role.getId(), null, view, null);
        return view;
    }
}
