package com.solvrae.workforcemanagement.organization.internal.worksite.usecase;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSite;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSiteRepository;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSiteTimezone;
import com.solvrae.workforcemanagement.organization.internal.worksite.query.WorkSiteView;

@Component
@RequiredArgsConstructor
public class CreateWorkSiteUseCase {
    public record Command(UUID clientCompanyId, String name, BigDecimal latitude, BigDecimal longitude, int radiusM,
            String timezone) {
    }

    private final WorkSiteRepository repository;
    private final AuditTrail audit;

    @Transactional
    public WorkSiteView execute(UUID actorId, Command command) {
        WorkSiteTimezone.require(command.timezone());
        WorkSite saved = repository.save(
                new WorkSite(command.clientCompanyId(), command.name().trim(), command.latitude(),
                        command.longitude(), command.radiusM(), command.timezone()));
        WorkSiteView view = WorkSiteView.from(saved);
        audit.record(actorId, "WORK_SITE_CREATED", "work_site", saved.getId(), null, view, null);
        return view;
    }
}
