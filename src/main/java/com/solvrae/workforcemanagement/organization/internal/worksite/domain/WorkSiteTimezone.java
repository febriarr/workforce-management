package com.solvrae.workforcemanagement.organization.internal.worksite.domain;

import java.time.ZoneId;
import com.solvrae.workforcemanagement.common.exception.InvalidRequestException;

public final class WorkSiteTimezone {
    private WorkSiteTimezone() {
    }

    public static void require(String timezone) {
        if (!ZoneId.getAvailableZoneIds().contains(timezone)) {
            throw new InvalidRequestException("Unknown timezone " + timezone);
        }
    }
}
