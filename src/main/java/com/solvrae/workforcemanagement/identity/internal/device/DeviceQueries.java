package com.solvrae.workforcemanagement.identity.internal.device;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.identity.internal.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.domain.UserDeviceRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DeviceQueries {
    private final UserDeviceRepository devices;

    public List<DeviceView> byStatus(UserDevice.Status status) {
        return devices.findByStatusOrderByCreatedAtAsc(status).stream().map(DeviceView::from).toList();
    }

    public List<DeviceView> byUser(UUID userId) {
        return devices.findByUserIdOrderByCreatedAtDesc(userId).stream().map(DeviceView::from).toList();
    }
}
