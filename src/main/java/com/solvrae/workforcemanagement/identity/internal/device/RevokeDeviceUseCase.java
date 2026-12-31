package com.solvrae.workforcemanagement.identity.internal.device;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.identity.internal.domain.User;
import com.solvrae.workforcemanagement.identity.internal.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.domain.UserDeviceRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.SessionTerminator;
import com.solvrae.workforcemanagement.identity.internal.user.UserGuard;

/** Dipakai saat HP hilang. Session di device tersebut ikut diputus. */
@Component
@RequiredArgsConstructor
public class RevokeDeviceUseCase {
    private final UserDeviceRepository devices;
    private final UserGuard guard;
    private final SessionTerminator sessions;
    private final AuditTrail audit;

    @Transactional
    public DeviceView execute(AppPrincipal actor, UUID deviceId) {
        UserDevice device = devices.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device " + deviceId));
        User user = guard.manageable(actor, device.getUserId());
        DeviceView before = DeviceView.from(device);
        device.revoke();
        if (device.getDeviceKeyHash().equals(user.getActiveDeviceHash())) {
            sessions.end(user);
        }
        DeviceView after = DeviceView.from(device);
        audit.record(actor.userId(), "DEVICE_REVOKED", "user_device", deviceId, before, after, null);
        return after;
    }
}
