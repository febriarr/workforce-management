package com.solvrae.workforcemanagement.organization.internal.worksite.usecase;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSite;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSiteRepository;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSiteTimezone;
import com.solvrae.workforcemanagement.organization.internal.worksite.query.WorkSiteView;

@Component
@RequiredArgsConstructor
public class UpdateWorkSiteUseCase {
    public record Command(String name, BigDecimal latitude, BigDecimal longitude, int radiusM, String timezone,
            boolean active) {
    }

    private final WorkSiteRepository repository;
    private final AuditTrail audit;

    @Transactional
    public WorkSiteView execute(UUID actorId, UUID id, Command command) {
        WorkSiteTimezone.require(command.timezone());
        WorkSite found = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("WorkSite " + id));
        WorkSiteView before = WorkSiteView.from(found);
        found.update(command.name().trim(), command.latitude(), command.longitude(), command.radiusM(),
                command.timezone(), command.active());
        WorkSiteView after = WorkSiteView.from(found);
        audit.record(actorId, "WORK_SITE_UPDATED", "work_site", id, before, after, null);
        return after;
    }
}
