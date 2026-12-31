package com.solvrae.workforcemanagement.identity;

import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.solvrae.workforcemanagement.common.exception.AccessForbiddenException;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserAccessPolicy;

class UserAccessPolicyTests {
    private final UUID adminId = UUID.randomUUID();
    private final AppPrincipal admin = new AppPrincipal(adminId, null, "admin", Set.of("ADMIN"),
            Set.of("user:read", "user:write"), false);

    private UserAccessPolicy.Subject subject(String role, String permission) {
        return new UserAccessPolicy.Subject(UUID.randomUUID(), Set.of(role), Set.of(permission));
    }

    @Test
    void adminManagesOrdinaryUser() {
        assertDoesNotThrow(() -> UserAccessPolicy.requireManageable(admin, subject("STAFF", "user:read")));
    }

    @Test
    void adminCannotTouchAdminsOrGrantMoreThanOwned() {
        for (var target : new UserAccessPolicy.Subject[] {
                subject("ADMIN", "user:read"),
                subject("SUPER_ADMIN", "user:read"),
                subject("STAFF", "role:write")}) {
            assertThrows(AccessForbiddenException.class, () -> UserAccessPolicy.requireManageable(admin, target));
        }
    }

    @Test
    void nobodyManagesThemselves() {
        assertThrows(AccessForbiddenException.class, () -> UserAccessPolicy.requireNotSelf(admin, adminId));
    }
}
