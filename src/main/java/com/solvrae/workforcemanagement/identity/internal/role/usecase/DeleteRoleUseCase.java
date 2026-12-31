package com.solvrae.workforcemanagement.identity.internal.role.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.AccessForbiddenException;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.role.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.role.query.RoleView;
import com.solvrae.workforcemanagement.identity.internal.role.service.RoleRules;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

@Component
@RequiredArgsConstructor
public class DeleteRoleUseCase {
    private final RoleRepository roles;
    private final UserRepository users;
    private final RoleRules rules;
    private final AuditTrail audit;

    @Transactional
    public void execute(AppPrincipal actor, UUID id) {
        rules.requireSuperAdmin(actor);
        Role role = roles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role " + id));
        if (role.isSystemRole()) {
            throw new AccessForbiddenException("System role cannot be deleted: " + id);
        }
        if (users.existsByRoleId(id)) {
            throw new ConflictException("Role is still assigned: " + id);
        }
        RoleView before = RoleView.from(role);
        roles.delete(role);
        audit.record(actor.userId(), "ROLE_DELETED", "role", id, before, null, null);
    }
}
