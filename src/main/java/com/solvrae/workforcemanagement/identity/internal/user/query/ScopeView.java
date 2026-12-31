package com.solvrae.workforcemanagement.identity.internal.user.query;

import java.util.List;
import java.util.UUID;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserScope;

public record ScopeView(List<UUID> departmentIds, List<UUID> divisionIds) {
    public static ScopeView from(List<UserScope> scopes) {
        return new ScopeView(
                scopes.stream().map(UserScope::getDepartmentId).filter(id -> id != null).toList(),
                scopes.stream().map(UserScope::getDivisionId).filter(id -> id != null).toList());
    }
}
