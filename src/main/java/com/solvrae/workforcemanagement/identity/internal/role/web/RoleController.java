package com.solvrae.workforcemanagement.identity.internal.role.web;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.identity.internal.role.query.RoleQueries;
import com.solvrae.workforcemanagement.identity.internal.role.query.RoleView;
import com.solvrae.workforcemanagement.identity.internal.role.usecase.CreateRoleUseCase;
import com.solvrae.workforcemanagement.identity.internal.role.usecase.DeleteRoleUseCase;
import com.solvrae.workforcemanagement.identity.internal.role.usecase.UpdateRoleUseCase;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RoleController {
    public record CreateRequest(@NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{2,49}") String code,
            @NotBlank @Size(max = 100) String name, @Size(max = 255) String description,
            @NotNull Set<@NotBlank String> permissions) {
    }

    public record UpdateRequest(@NotBlank @Size(max = 100) String name, @Size(max = 255) String description,
            @NotNull Set<@NotBlank String> permissions) {
    }

    private final RoleQueries queries;
    private final CreateRoleUseCase createRole;
    private final UpdateRoleUseCase updateRole;
    private final DeleteRoleUseCase deleteRole;

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('role:read')")
    public List<RoleView> list() {
        return queries.list();
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('role:read')")
    public List<String> permissions() {
        return queries.permissionCodes();
    }

    @PostMapping("/roles")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('role:write')")
    public RoleView create(@AuthenticationPrincipal AppPrincipal actor, @Valid @RequestBody CreateRequest body) {
        return createRole.execute(actor,
                new CreateRoleUseCase.Command(body.code(), body.name(), body.description(), body.permissions()));
    }

    @PutMapping("/roles/{id}")
    @PreAuthorize("hasAuthority('role:write')")
    public RoleView update(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest body) {
        return updateRole.execute(actor, id,
                new UpdateRoleUseCase.Command(body.name(), body.description(), body.permissions()));
    }

    @DeleteMapping("/roles/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('role:write')")
    public void delete(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id) {
        deleteRole.execute(actor, id);
    }
}
