package com.solvrae.workforcemanagement.identity.internal.device.query;

import java.time.Instant;
import java.util.UUID;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;

public record DeviceView(UUID id, UUID userId, UserDevice.Platform platform, String model, UserDevice.Status status,
        UUID approvedBy, Instant approvedAt, Instant lastSeenAt) {
    public static DeviceView from(UserDevice d) {
        return new DeviceView(d.getId(), d.getUserId(), d.getPlatform(), d.getModel(), d.getStatus(),
                d.getApprovedBy(), d.getApprovedAt(), d.getLastSeenAt());
    }
}
