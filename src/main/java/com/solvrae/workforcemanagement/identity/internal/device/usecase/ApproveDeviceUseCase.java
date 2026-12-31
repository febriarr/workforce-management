package com.solvrae.workforcemanagement.identity.internal.device.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDeviceRepository;
import com.solvrae.workforcemanagement.identity.internal.device.query.DeviceView;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.user.service.UserGuard;

/** Menyetujui device baru sekaligus mencabut device aktif sebelumnya. */
@Component
@RequiredArgsConstructor
public class ApproveDeviceUseCase {
    private final UserDeviceRepository devices;
    private final UserGuard guard;
    private final AuditTrail audit;

    @Transactional
    public DeviceView execute(AppPrincipal actor, UUID deviceId) {
        UserDevice device = devices.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device " + deviceId));
        guard.manageable(actor, device.getUserId());
        if (device.getStatus() == UserDevice.Status.ACTIVE) {
            return DeviceView.from(device);
        }
        devices.findByUserIdAndStatus(device.getUserId(), UserDevice.Status.ACTIVE).ifPresent(previous -> {
            previous.revoke();
            // Harus tersimpan lebih dulu karena index hanya mengizinkan satu device aktif
            devices.saveAndFlush(previous);
        });
        if (devices.existsByDeviceKeyHashAndStatus(device.getDeviceKeyHash(), UserDevice.Status.ACTIVE)) {
            throw new ConflictException("Device is active on another account: " + deviceId);
        }
        DeviceView before = DeviceView.from(device);
        device.activate(actor.userId());
        DeviceView after = DeviceView.from(device);
        audit.record(actor.userId(), "DEVICE_APPROVED", "user_device", deviceId, before, after, null);
        return after;
    }
}
