package com.solvrae.workforcemanagement.identity.internal;

import java.util.List;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.common.security.PermissionDefinition;
import com.solvrae.workforcemanagement.common.security.PermissionProvider;

@Component
public class IdentityPermissions implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition("user:read", "Melihat user", true),
                new PermissionDefinition("user:write", "Membuat dan mengubah user", true),
                new PermissionDefinition("role:read", "Melihat role dan permission", true),
                new PermissionDefinition("role:write", "Mengelola role", false),
                new PermissionDefinition("device:read", "Melihat device karyawan", true),
                new PermissionDefinition("device:write", "Menyetujui dan mencabut device", true),
                new PermissionDefinition("system:read", "Melihat informasi teknis aplikasi", false));
    }
}
