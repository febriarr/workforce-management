package com.solvrae.workforcemanagement.organization.internal.clientcompany.web;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.common.security.CurrentUser;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.query.ClientCompanyQueries;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.query.ClientCompanyView;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.usecase.CreateClientCompanyUseCase;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.usecase.UpdateClientCompanyUseCase;

@RestController
@RequestMapping("/api/v1/client-companies")
@RequiredArgsConstructor
public class ClientCompanyController {
    public record CreateRequest(@NotBlank @Size(max = 30) String code, @NotBlank @Size(max = 150) String name) {
    }

    public record UpdateRequest(@NotBlank @Size(max = 150) String name, @NotNull Boolean active) {
    }

    private final ClientCompanyQueries queries;
    private final CreateClientCompanyUseCase create;
    private final UpdateClientCompanyUseCase update;

    @GetMapping
    @PreAuthorize("hasAuthority('organization:read')")
    public List<ClientCompanyView> list() {
        return queries.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('organization:write')")
    public ClientCompanyView create(@AuthenticationPrincipal CurrentUser actor, @Valid @RequestBody CreateRequest body) {
        return create.execute(actor.userId(),
                new CreateClientCompanyUseCase.Command(body.code(), body.name()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('organization:write')")
    public ClientCompanyView update(@AuthenticationPrincipal CurrentUser actor, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest body) {
        return update.execute(actor.userId(), id, body.name(), body.active());
    }
}
