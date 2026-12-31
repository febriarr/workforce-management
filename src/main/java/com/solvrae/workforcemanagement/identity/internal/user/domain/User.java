package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import com.solvrae.workforcemanagement.common.persistence.BaseEntity;
import com.solvrae.workforcemanagement.identity.internal.role.domain.Role;

@Entity
@Table(name = "app_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {
    public enum Status { ACTIVE, DISABLED }

    @Column(name = "employee_id")
    private UUID employeeId;
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "login_id")
    private String loginId;
    private String email;
    @Column(name = "password_hash")
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;
    @Column(name = "must_change_password")
    private boolean mustChangePassword = true;
    @Column(name = "failed_login_attempts")
    private int failedLoginAttempts;
    @Column(name = "locked_until")
    private Instant lockedUntil;
    @Column(name = "active_session_id")
    private String activeSessionId;
    @Column(name = "active_device_hash")
    private String activeDeviceHash;

    @ManyToMany
    @BatchSize(size = 50)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public User(String loginId, String email, String fullName, String passwordHash, UUID employeeId,
            Set<Role> roles) {
        this.loginId = loginId;
        this.email = email;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.employeeId = employeeId;
        this.roles.addAll(roles);
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public void recordFailedLogin(int maxAttempts, Duration lockDuration, Instant now) {
        failedLoginAttempts++;
        if (failedLoginAttempts >= maxAttempts) {
            lockedUntil = now.plus(lockDuration);
            failedLoginAttempts = 0;
        }
    }

    public void recordSuccessfulLogin() {
        failedLoginAttempts = 0;
        lockedUntil = null;
    }

    public void bindSession(String sessionId, String deviceHash) {
        activeSessionId = sessionId;
        activeDeviceHash = deviceHash;
    }

    public void clearSession() {
        bindSession(null, null);
    }

    public void changePassword(String newHash, boolean mustChange) {
        passwordHash = newHash;
        mustChangePassword = mustChange;
        recordSuccessfulLogin();
    }

    public void updateProfile(String email, String fullName) {
        this.email = email;
        this.fullName = fullName;
    }

    public void replaceRoles(Set<Role> newRoles) {
        roles.clear();
        roles.addAll(newRoles);
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
