package com.solvrae.workforcemanagement.identity.internal.role.query;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;

public record RoleView(UUID id, String code, String name, String description, boolean systemRole,
        Set<String> permissions) {
    public static RoleView from(Role role) {
        return new RoleView(role.getId(), role.getCode(), role.getName(), role.getDescription(), role.isSystemRole(),
                role.getPermissions().stream().map(Permission::getCode).collect(Collectors.toSet()));
    }
}
