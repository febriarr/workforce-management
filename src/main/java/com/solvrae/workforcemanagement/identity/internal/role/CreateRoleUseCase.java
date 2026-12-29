package com.solvrae.workforcemanagement.identity.internal.role;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.identity.internal.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@Component
@RequiredArgsConstructor
public class CreateRoleUseCase {
    private final RoleRepository roles;
    private final RoleRules rules;
    private final AuditTrail audit;

    @Transactional
    public RoleView execute(AppPrincipal actor, String code, String name, String description,
            Set<String> permissionCodes) {
        rules.requireSuperAdmin(actor);
        if (roles.existsByCode(code)) {
            throw new ConflictException("Role already exists: " + code);
        }
        Role role = new Role(code, name, description);
        role.update(name, description, rules.resolve(permissionCodes));
        roles.save(role);
        RoleView view = RoleView.from(role);
        audit.record(actor.userId(), "ROLE_CREATED", "role", role.getId(), null, view, null);
        return view;
    }
}
