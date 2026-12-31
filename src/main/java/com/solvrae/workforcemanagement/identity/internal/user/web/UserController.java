package com.solvrae.workforcemanagement.identity.internal.user.web;

import java.util.Set;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.common.web.PageResponse;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.query.ScopeView;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserQueries;
import com.solvrae.workforcemanagement.identity.internal.user.query.UserView;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.AssignRolesUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.ChangeUserStatusUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.CreateUserUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.ResetPasswordUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.RevokeSessionUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.SetUserScopesUseCase;
import com.solvrae.workforcemanagement.identity.internal.user.usecase.UpdateUserUseCase;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    public record CreateRequest(
            @NotBlank @Pattern(regexp = "[a-zA-Z0-9._-]{3,50}") String loginId,
            @Email @Size(max = 255) String email,
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Size(max = 200) String password,
            UUID employeeId,
            @NotEmpty Set<@NotNull UUID> roleIds) {
        @Override
        public String toString() {
            return "CreateRequest[***]";
        }
    }

    public record UpdateRequest(@Email @Size(max = 255) String email, @NotBlank @Size(max = 150) String fullName) {
    }

    public record RolesRequest(@NotEmpty Set<@NotNull UUID> roleIds) {
    }

    public record ScopesRequest(@NotNull Set<@NotNull UUID> departmentIds, @NotNull Set<@NotNull UUID> divisionIds) {
    }

    public record StatusRequest(@NotNull User.Status status) {
    }

    public record PasswordRequest(@NotBlank @Size(max = 200) String temporaryPassword) {
        @Override
        public String toString() {
            return "PasswordRequest[***]";
        }
    }

    private final UserQueries queries;
    private final CreateUserUseCase createUser;
    private final UpdateUserUseCase updateUser;
    private final AssignRolesUseCase assignRoles;
    private final SetUserScopesUseCase setScopes;
    private final ChangeUserStatusUseCase changeStatus;
    private final ResetPasswordUseCase resetPassword;
    private final RevokeSessionUseCase revokeSession;

    @GetMapping
    @PreAuthorize("hasAuthority('user:read')")
    public PageResponse<UserView> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return queries.list(page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:read')")
    public UserView get(@PathVariable UUID id) {
        return queries.get(id);
    }

    @GetMapping("/{id}/scopes")
    @PreAuthorize("hasAuthority('user:read')")
    public ScopeView scopes(@PathVariable UUID id) {
        return queries.scopes(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('user:write')")
    public UserView create(@AuthenticationPrincipal AppPrincipal actor, @Valid @RequestBody CreateRequest body) {
        return createUser.execute(actor,
                new CreateUserUseCase.Command(body.loginId(), body.email(), body.fullName(), body.password(),
                        body.employeeId(), body.roleIds()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('user:write')")
    public UserView update(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest body) {
        return updateUser.execute(actor, id,
                new UpdateUserUseCase.Command(body.email(), body.fullName()));
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:write')")
    public UserView roles(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody RolesRequest body) {
        return assignRoles.execute(actor, id, body.roleIds());
    }

    @PutMapping("/{id}/scopes")
    @PreAuthorize("hasAuthority('user:write')")
    public ScopeView replaceScopes(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody ScopesRequest body) {
        return setScopes.execute(actor, id,
                new SetUserScopesUseCase.Command(body.departmentIds(), body.divisionIds()));
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('user:write')")
    public void status(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody StatusRequest body) {
        changeStatus.execute(actor, id, body.status());
    }

    @PostMapping("/{id}/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('user:write')")
    public void reset(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody PasswordRequest body) {
        resetPassword.execute(actor, id, body.temporaryPassword());
    }

    @DeleteMapping("/{id}/session")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('user:write')")
    public void endSession(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id) {
        revokeSession.execute(actor, id);
    }
}
