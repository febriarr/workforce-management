package com.solvrae.workforcemanagement.identity.internal.device.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDeviceRepository extends JpaRepository<UserDevice, UUID> {
    Optional<UserDevice> findByUserIdAndDeviceKeyHash(UUID userId, String deviceKeyHash);

    Optional<UserDevice> findByUserIdAndStatus(UUID userId, UserDevice.Status status);

    List<UserDevice> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<UserDevice> findByStatusOrderByCreatedAtAsc(UserDevice.Status status);

    boolean existsByUserId(UUID userId);

    boolean existsByDeviceKeyHashAndStatus(String deviceKeyHash, UserDevice.Status status);
}
