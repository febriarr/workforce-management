package com.solvrae.workforcemanagement.identity.internal.user.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.common.exception.InvalidRequestException;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.role.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserAccessPolicy;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

/** Bagian yang dipakai bersama oleh use case yang mengubah akun orang lain. Dipanggil di dalam transaksi. */
@Component
@RequiredArgsConstructor
public class UserGuard {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PermissionRepository permissions;

    /** Mengunci dan mengembalikan user yang boleh dikelola pelaku. */
    public User manageable(AppPrincipal actor, UUID id) {
        UserAccessPolicy.requireNotSelf(actor, id);
        User user = users.findForUpdateById(id).orElseThrow(() -> new ResourceNotFoundException("User " + id));
        requireAllowed(actor, id, user.getRoles());
        return user;
    }

    public void requireAllowed(AppPrincipal actor, UUID targetId, Set<Role> targetRoles) {
        Set<String> codes = targetRoles.stream().map(Role::getCode).collect(Collectors.toSet());
        Set<String> granted = codes.contains(Role.SUPER_ADMIN)
                ? permissions.findAll().stream().map(Permission::getCode).collect(Collectors.toSet())
                : targetRoles.stream().flatMap(role -> role.getPermissions().stream())
                        .map(Permission::getCode).collect(Collectors.toSet());
        UserAccessPolicy.requireManageable(actor, new UserAccessPolicy.Subject(targetId, codes, granted));
    }

    public Set<Role> resolveRoles(Set<UUID> roleIds) {
        List<Role> found = roles.findAllById(roleIds);
        if (found.size() != roleIds.size()) {
            throw new InvalidRequestException("Unknown role in " + roleIds);
        }
        return new HashSet<>(found);
    }
}
