package com.solvrae.workforcemanagement.identity.internal.bootstrap;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.common.security.PermissionProvider;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.role.domain.RoleRepository;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

/** Mendaftarkan permission semua modul dan membuat SUPER_ADMIN pertama. Aman dijalankan berulang. */
@Component
@Slf4j
public class IdentityBootstrap implements ApplicationRunner {
    private final List<PermissionProvider> providers;
    private final PermissionRepository permissions;
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public IdentityBootstrap(List<PermissionProvider> providers, PermissionRepository permissions,
            RoleRepository roles, UserRepository users, PasswordEncoder encoder,
            @Value("${app.bootstrap.username}") String username,
            @Value("${app.bootstrap.password:}") String password) {
        this.providers = providers;
        this.permissions = permissions;
        this.roles = roles;
        this.users = users;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role admin = roles.findByCode(Role.ADMIN).orElseThrow();
        providers.stream().flatMap(provider -> provider.permissions().stream()).forEach(definition -> {
            if (permissions.findByCode(definition.name()).isEmpty()) {
                Permission saved = permissions.save(new Permission(definition.name(), definition.description()));
                if (definition.grantedToAdmin()) {
                    admin.grant(saved);
                }
            }
        });
        if (users.existsByRoleCode(Role.SUPER_ADMIN)) {
            return;
        }
        if (password.isBlank()) {
            log.warn("No SUPER_ADMIN exists. Set APP_BOOTSTRAP_PASSWORD and restart.");
            return;
        }
        PasswordPolicy.validate(password);
        Role superAdmin = roles.findByCode(Role.SUPER_ADMIN).orElseThrow();
        users.save(new User(username.toLowerCase(Locale.ROOT), null, "Super Admin", encoder.encode(password), null,
                Set.of(superAdmin)));
        log.info("Initial SUPER_ADMIN created: {}", username);
    }
}
