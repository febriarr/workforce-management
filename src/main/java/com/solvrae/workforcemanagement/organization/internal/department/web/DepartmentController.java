package com.solvrae.workforcemanagement.organization.internal.department.web;

import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.common.security.CurrentUser;
import com.solvrae.workforcemanagement.organization.internal.department.query.DepartmentQueries;
import com.solvrae.workforcemanagement.organization.internal.department.query.DepartmentView;
import com.solvrae.workforcemanagement.organization.internal.department.usecase.CreateDepartmentUseCase;
import com.solvrae.workforcemanagement.organization.internal.department.usecase.UpdateDepartmentUseCase;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
public class DepartmentController {
    public record CreateRequest(@NotNull UUID clientCompanyId, @NotBlank @Size(max = 150) String name) {
    }

    public record UpdateRequest(@NotBlank @Size(max = 150) String name, @NotNull Boolean active) {
    }

    private final DepartmentQueries queries;
    private final CreateDepartmentUseCase create;
    private final UpdateDepartmentUseCase update;

    @GetMapping
    @PreAuthorize("hasAuthority('organization:read')")
    public List<DepartmentView> list(@RequestParam UUID clientCompanyId) {
        return queries.list(clientCompanyId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('organization:write')")
    public DepartmentView create(@AuthenticationPrincipal CurrentUser actor, @Valid @RequestBody CreateRequest body) {
        return create.execute(actor.userId(), body.clientCompanyId(), body.name());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('organization:write')")
    public DepartmentView update(@AuthenticationPrincipal CurrentUser actor, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest body) {
        return update.execute(actor.userId(), id, body.name(), body.active());
    }
}
