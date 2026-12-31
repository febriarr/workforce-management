package com.solvrae.workforcemanagement.identity.internal.security;

import java.io.Serial;
import java.io.Serializable;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.solvrae.workforcemanagement.common.security.CurrentUser;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;

/** Identitas user yang sedang login. Ikut diserialisasi ke tabel session, jadi jangan masukkan entity atau password. */
public record AppPrincipal(UUID userId, UUID employeeId, String loginId, Set<String> roles, Set<String> permissions,
        boolean mustChangePassword) implements CurrentUser, Principal, Serializable {

    @Serial
    private static final long serialVersionUID = 2L;

    /** SUPER_ADMIN selalu mendapat seluruh permission, termasuk milik modul baru. */
    public static AppPrincipal from(User user, PermissionRepository permissionRepository) {
        Set<String> roles = user.getRoles().stream().map(Role::getCode).collect(Collectors.toSet());
        Set<String> permissions = roles.contains(Role.SUPER_ADMIN)
                ? permissionRepository.findAll().stream().map(Permission::getCode).collect(Collectors.toSet())
                : user.getRoles().stream().flatMap(role -> role.getPermissions().stream())
                        .map(Permission::getCode).collect(Collectors.toSet());
        return new AppPrincipal(user.getId(), user.getEmployeeId(), user.getLoginId(), roles, permissions,
                user.isMustChangePassword());
    }

    @Override
    public String getName() {
        return userId.toString();
    }

    public boolean isSuperAdmin() {
        return roles.contains(Role.SUPER_ADMIN);
    }

    /** Akun karyawan biasa boleh punya session panjang. Admin dan akun tanpa data karyawan tidak. */
    public boolean isLongSessionAllowed() {
        return employeeId != null && !roles.contains(Role.SUPER_ADMIN) && !roles.contains(Role.ADMIN);
    }

    public Authentication toAuthentication() {
        List<SimpleGrantedAuthority> authorities = permissions.stream().map(SimpleGrantedAuthority::new).toList();
        return UsernamePasswordAuthenticationToken.authenticated(this, null, authorities);
    }
}
