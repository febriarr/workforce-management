package com.solvrae.workforcemanagement.organization.internal.worksite.query;

import java.math.BigDecimal;
import java.util.UUID;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSite;

public record WorkSiteView(UUID id, UUID clientCompanyId, String name, BigDecimal latitude, BigDecimal longitude,
        int radiusM, String timezone, boolean active) {
    public static WorkSiteView from(WorkSite s) {
        return new WorkSiteView(s.getId(), s.getClientCompanyId(), s.getName(), s.getLatitude(), s.getLongitude(),
                s.getRadiusM(), s.getTimezone(), s.isActive());
    }
}
