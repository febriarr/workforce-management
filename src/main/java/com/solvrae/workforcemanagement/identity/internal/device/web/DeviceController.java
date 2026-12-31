package com.solvrae.workforcemanagement.identity.internal.device.web;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.device.query.DeviceQueries;
import com.solvrae.workforcemanagement.identity.internal.device.query.DeviceView;
import com.solvrae.workforcemanagement.identity.internal.device.usecase.ApproveDeviceUseCase;
import com.solvrae.workforcemanagement.identity.internal.device.usecase.RevokeDeviceUseCase;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {
    private final DeviceQueries queries;
    private final ApproveDeviceUseCase approve;
    private final RevokeDeviceUseCase revoke;

    /** Tanpa userId menampilkan antrean device berdasarkan status, default yang menunggu persetujuan. */
    @GetMapping
    @PreAuthorize("hasAuthority('device:read')")
    public List<DeviceView> list(@RequestParam(required = false) UUID userId,
            @RequestParam(defaultValue = "PENDING") UserDevice.Status status) {
        return userId != null ? queries.byUser(userId) : queries.byStatus(status);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('device:write')")
    public DeviceView approve(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id) {
        return approve.execute(actor, id);
    }

    @PostMapping("/{id}/revoke")
    @PreAuthorize("hasAuthority('device:write')")
    public DeviceView revoke(@AuthenticationPrincipal AppPrincipal actor, @PathVariable UUID id) {
        return revoke.execute(actor, id);
    }
}
