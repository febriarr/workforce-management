package com.solvrae.workforcemanagement.identity.internal.user.usecase;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.InvalidRequestException;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserScope;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserScopeRepository;
import com.solvrae.workforcemanagement.identity.internal.user.query.ScopeView;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;
import com.solvrae.workforcemanagement.organization.OrganizationService;

/** Mengganti seluruh cakupan data user, misalnya kepala divisi hanya melihat divisinya. */
@Component
@RequiredArgsConstructor
public class SetUserScopesUseCase {
    public record Command(Set<UUID> departmentIds, Set<UUID> divisionIds) {
    }

    private final UserGuard guard;
    private final UserScopeRepository scopes;
    private final OrganizationService organization;
    private final AuditTrail audit;

    @Transactional
    public ScopeView execute(AppPrincipal actor, UUID userId, Command command) {
        guard.manageable(actor, userId);
        if (!command.departmentIds().stream().allMatch(organization::departmentExists)
                || !command.divisionIds().stream().allMatch(organization::divisionExists)) {
            throw new InvalidRequestException("Unknown department or division");
        }
        ScopeView before = ScopeView.from(scopes.findByUserId(userId));
        scopes.removeAllOfUser(userId);
        List<UserScope> saved = scopes.saveAll(Stream.concat(
                command.departmentIds().stream().map(id -> UserScope.department(userId, id)),
                command.divisionIds().stream().map(id -> UserScope.division(userId, id))).toList());
        ScopeView after = ScopeView.from(saved);
        audit.record(actor.userId(), "USER_SCOPES_CHANGED", "app_user", userId, before, after, null);
        return after;
    }
}
