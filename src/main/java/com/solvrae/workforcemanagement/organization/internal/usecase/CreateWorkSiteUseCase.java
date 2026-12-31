package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.WorkSiteView;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSite;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSiteRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CreateWorkSiteUseCase {
    private final WorkSiteRepository repository;
    private final AuditTrail audit;

    @Transactional
    public WorkSiteView execute(UUID actorId, UUID clientCompanyId, String name, BigDecimal latitude,
            BigDecimal longitude, int radiusM, String timezone) {
        WorkSiteTimezone.require(timezone);
        WorkSite saved = repository.save(
                new WorkSite(clientCompanyId, name.trim(), latitude, longitude, radiusM, timezone));
        WorkSiteView view = WorkSiteView.from(saved);
        audit.record(actorId, "WORK_SITE_CREATED", "work_site", saved.getId(), null, view, null);
        return view;
    }
}
