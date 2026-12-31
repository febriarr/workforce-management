package com.solvrae.workforcemanagement.identity.internal.role.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.common.exception.AccessForbiddenException;
import com.solvrae.workforcemanagement.common.exception.InvalidRequestException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

/** Perubahan role hanya untuk SUPER_ADMIN. */
@Component
@RequiredArgsConstructor
public class RoleRules {
    private final PermissionRepository permissions;

    public void requireSuperAdmin(AppPrincipal actor) {
        if (!actor.isSuperAdmin()) {
            throw new AccessForbiddenException("Only SUPER_ADMIN may change roles");
        }
    }

    public Set<Permission> resolve(Set<String> codes) {
        List<Permission> found = permissions.findByCodeIn(codes);
        if (found.size() != codes.size()) {
            throw new InvalidRequestException("Unknown permission in " + codes);
        }
        return new HashSet<>(found);
    }
}
