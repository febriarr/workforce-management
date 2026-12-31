package com.solvrae.workforcemanagement.identity.internal.device.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDeviceRepository;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;

/**
 * Dipanggil di dalam transaksi login. Device pertama sebuah akun karyawan langsung aktif,
 * device berikutnya menunggu persetujuan admin. Login tetap boleh; yang nanti ditolak adalah absensi.
 */
@Component
@RequiredArgsConstructor
public class DeviceRegistrar {
    private final UserDeviceRepository devices;
    private final AuditTrail audit;

    public void register(User user, String deviceHash, UserDevice.Platform platform, String model) {
        if (user.getEmployeeId() == null || deviceHash == null) {
            return;
        }
        var known = devices.findByUserIdAndDeviceKeyHash(user.getId(), deviceHash);
        if (known.isPresent()) {
            known.get().seen();
            return;
        }
        boolean firstDevice = !devices.existsByUserId(user.getId())
                && !devices.existsByDeviceKeyHashAndStatus(deviceHash, UserDevice.Status.ACTIVE);
        UserDevice device = new UserDevice(user.getId(), deviceHash, platform, model);
        if (firstDevice) {
            device.activate(null);
        }
        devices.save(device);
        audit.record(user.getId(), "DEVICE_REGISTERED", "user_device", device.getId());
    }
}
