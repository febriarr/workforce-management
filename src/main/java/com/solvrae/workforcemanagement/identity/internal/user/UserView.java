package com.solvrae.workforcemanagement.identity.internal.user;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.solvrae.workforcemanagement.identity.internal.domain.Role;
import com.solvrae.workforcemanagement.identity.internal.domain.User;

public record UserView(UUID id, String loginId, String email, String fullName, UUID employeeId, User.Status status,
        Set<String> roles) {
    static UserView from(User user) {
        return new UserView(user.getId(), user.getLoginId(), user.getEmail(), user.getFullName(), user.getEmployeeId(),
                user.getStatus(), user.getRoles().stream().map(Role::getCode).collect(Collectors.toSet()));
    }
}
