package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.util.Set;
import java.util.UUID;
import com.solvrae.workforcemanagement.common.exception.AccessForbiddenException;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

/** Aturan siapa boleh mengelola siapa. Permission menjawab "boleh apa", kelas ini menjawab "terhadap siapa". */
public final class UserAccessPolicy {
    public record Subject(UUID id, Set<String> roles, Set<String> permissions) {
    }

    private UserAccessPolicy() {
    }

    /**
     * Berlaku untuk keadaan target sebelum dan sesudah perubahan.
     * SUPER_ADMIN bebas. Selain itu: target bukan SUPER_ADMIN atau ADMIN,
     * dan target tidak boleh punya permission di luar milik pelaku.
     */
    public static void requireManageable(AppPrincipal actor, Subject target) {
        if (actor.isSuperAdmin()) {
            return;
        }
        boolean allowed = !target.roles().contains(Role.SUPER_ADMIN)
                && !target.roles().contains(Role.ADMIN)
                && actor.permissions().containsAll(target.permissions());
        if (!allowed) {
            throw new AccessForbiddenException("User " + actor.userId() + " may not manage user " + target.id());
        }
    }

    /** Mencegah user menaikkan haknya sendiri atau mengunci dirinya, termasuk SUPER_ADMIN terakhir. */
    public static void requireNotSelf(AppPrincipal actor, UUID targetId) {
        if (actor.userId().equals(targetId)) {
            throw new AccessForbiddenException("Self management is not allowed: " + targetId);
        }
    }
}
