package com.solvrae.workforcemanagement.identity.internal.role;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.solvrae.workforcemanagement.identity.internal.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.domain.Role;

public record RoleView(UUID id, String code, String name, String description, boolean systemRole,
        Set<String> permissions) {
    static RoleView from(Role role) {
        return new RoleView(role.getId(), role.getCode(), role.getName(), role.getDescription(), role.isSystemRole(),
                role.getPermissions().stream().map(Permission::getCode).collect(Collectors.toSet()));
    }
}
