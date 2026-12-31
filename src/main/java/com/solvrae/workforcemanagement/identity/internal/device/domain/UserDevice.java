package com.solvrae.workforcemanagement.identity.internal.device.domain;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;

/** public_key disiapkan untuk attestation dan belum diisi. */
@Entity
@Table(name = "user_device")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserDevice extends BaseEntity {
    public enum Status { PENDING, ACTIVE, REVOKED }
    public enum Platform { ANDROID, IOS, WEB, UNKNOWN }

    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "device_key_hash")
    private String deviceKeyHash;
    @Enumerated(EnumType.STRING)
    private Platform platform;
    private String model;
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;
    @Column(name = "approved_by")
    private UUID approvedBy;
    @Column(name = "approved_at")
    private Instant approvedAt;
    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    public UserDevice(UUID userId, String deviceKeyHash, Platform platform, String model) {
        this.userId = userId;
        this.deviceKeyHash = deviceKeyHash;
        this.platform = platform;
        this.model = model;
        this.lastSeenAt = Instant.now();
    }

    /** @param approver null bila aktif otomatis sebagai device pertama */
    public void activate(UUID approver) {
        status = Status.ACTIVE;
        approvedBy = approver;
        approvedAt = Instant.now();
    }

    public void revoke() {
        status = Status.REVOKED;
    }

    public void seen() {
        lastSeenAt = Instant.now();
    }
}
