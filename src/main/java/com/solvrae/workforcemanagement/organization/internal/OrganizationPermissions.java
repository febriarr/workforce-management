package com.solvrae.workforcemanagement.organization.internal;

import java.util.List;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.common.security.PermissionDefinition;
import com.solvrae.workforcemanagement.common.security.PermissionProvider;

@Component
public class OrganizationPermissions implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition("organization:read", "Melihat data organisasi", true),
                new PermissionDefinition("organization:write", "Mengelola data organisasi", false));
    }
}
