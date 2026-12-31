package com.solvrae.workforcemanagement.identity.internal.role;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.identity.internal.domain.Permission;
import com.solvrae.workforcemanagement.identity.internal.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.domain.RoleRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RoleQueries {
    private final RoleRepository roles;
    private final PermissionRepository permissions;

    public List<RoleView> list() {
        return roles.findAll().stream().map(RoleView::from).toList();
    }

    public List<String> permissionCodes() {
        return permissions.findAll().stream().map(Permission::getCode).sorted().toList();
    }
}
