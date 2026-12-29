package com.solvrae.workforcemanagement.organization.internal.usecase;

import java.time.ZoneId;
import com.solvrae.workforcemanagement.common.exception.InvalidRequestException;

final class WorkSiteTimezone {
    private WorkSiteTimezone() {
    }

    static void require(String timezone) {
        if (!ZoneId.getAvailableZoneIds().contains(timezone)) {
            throw new InvalidRequestException("Unknown timezone " + timezone);
        }
    }
}
