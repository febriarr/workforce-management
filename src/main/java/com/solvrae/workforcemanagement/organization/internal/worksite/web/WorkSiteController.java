package com.solvrae.workforcemanagement.organization.internal.worksite.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
import com.solvrae.workforcemanagement.organization.internal.worksite.query.WorkSiteQueries;
import com.solvrae.workforcemanagement.organization.internal.worksite.query.WorkSiteView;
import com.solvrae.workforcemanagement.organization.internal.worksite.usecase.CreateWorkSiteUseCase;
import com.solvrae.workforcemanagement.organization.internal.worksite.usecase.UpdateWorkSiteUseCase;

@RestController
@RequestMapping("/api/v1/work-sites")
@RequiredArgsConstructor
public class WorkSiteController {
    public record CreateRequest(@NotNull UUID clientCompanyId, @NotBlank @Size(max = 150) String name,
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
            @Min(1) @Max(5000) int radiusM, @NotBlank @Size(max = 50) String timezone) {
    }

    public record UpdateRequest(@NotBlank @Size(max = 150) String name,
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
            @Min(1) @Max(5000) int radiusM, @NotBlank @Size(max = 50) String timezone, @NotNull Boolean active) {
    }

    private final WorkSiteQueries queries;
    private final CreateWorkSiteUseCase create;
    private final UpdateWorkSiteUseCase update;

    @GetMapping
    @PreAuthorize("hasAuthority('organization:read')")
    public List<WorkSiteView> list(@RequestParam UUID clientCompanyId) {
        return queries.list(clientCompanyId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('organization:write')")
    public WorkSiteView create(@AuthenticationPrincipal CurrentUser actor, @Valid @RequestBody CreateRequest body) {
        return create.execute(actor.userId(),
                new CreateWorkSiteUseCase.Command(body.clientCompanyId(), body.name(), body.latitude(),
                        body.longitude(), body.radiusM(), body.timezone()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('organization:write')")
    public WorkSiteView update(@AuthenticationPrincipal CurrentUser actor, @PathVariable UUID id,
            @Valid @RequestBody UpdateRequest body) {
        return update.execute(actor.userId(), id,
                new UpdateWorkSiteUseCase.Command(body.name(), body.latitude(), body.longitude(), body.radiusM(),
                        body.timezone(), body.active()));
    }
}
