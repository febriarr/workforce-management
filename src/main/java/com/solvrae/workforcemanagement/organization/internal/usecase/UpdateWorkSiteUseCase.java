package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.WorkSiteView;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSite;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSiteRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UpdateWorkSiteUseCase {
    private final WorkSiteRepository repository;
    private final AuditTrail audit;

    @Transactional
    public WorkSiteView execute(UUID actorId, UUID id, String name, BigDecimal latitude, BigDecimal longitude,
            int radiusM, String timezone, boolean active) {
        WorkSiteTimezone.require(timezone);
        WorkSite found = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("WorkSite " + id));
        WorkSiteView before = WorkSiteView.from(found);
        found.update(name.trim(), latitude, longitude, radiusM, timezone, active);
        WorkSiteView after = WorkSiteView.from(found);
        audit.record(actorId, "WORK_SITE_UPDATED", "work_site", id, before, after, null);
        return after;
    }
}
