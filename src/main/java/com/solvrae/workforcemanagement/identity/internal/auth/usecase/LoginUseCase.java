package com.solvrae.workforcemanagement.identity.internal.auth.usecase;

import java.time.Instant;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.IdentityError;
import com.solvrae.workforcemanagement.identity.internal.IdentityException;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.device.domain.DeviceKey;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.device.service.DeviceRegistrar;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AccountThrottle;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.SecurityProperties.SessionConflict;
import com.solvrae.workforcemanagement.identity.internal.security.SecurityProperties;
import com.solvrae.workforcemanagement.identity.internal.security.SessionTerminator;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

/**
 * Memverifikasi password lalu mengikat sessionId sebagai satu-satunya session aktif.
 * Semua kegagalan kredensial (tidak ada, nonaktif, terkunci, salah) memberi respons yang sama.
 */
@Component
public class LoginUseCase {
    public record Command(String loginId, String password, String deviceKey, UserDevice.Platform platform,
            String model, String sessionId, String clientIp) {
        @Override
        public String toString() {
            return "Command[***]";
        }
    }

    private final UserRepository users;
    private final PermissionRepository permissions;
    private final PasswordEncoder encoder;
    private final SecurityProperties properties;
    private final SessionTerminator sessions;
    private final DeviceRegistrar devices;
    private final AccountThrottle throttle;
    private final AuditTrail audit;
    private final TransactionTemplate transaction;
    private final String dummyHash;

    public LoginUseCase(UserRepository users, PermissionRepository permissions, PasswordEncoder encoder,
            SecurityProperties properties, SessionTerminator sessions, DeviceRegistrar devices,
            AccountThrottle throttle, AuditTrail audit, PlatformTransactionManager transactionManager) {
        this.users = users;
        this.permissions = permissions;
        this.encoder = encoder;
        this.properties = properties;
        this.sessions = sessions;
        this.devices = devices;
        this.throttle = throttle;
        this.audit = audit;
        this.transaction = new TransactionTemplate(transactionManager);
        this.dummyHash = encoder.encode("dummy-password-for-timing");
    }

    public AppPrincipal execute(Command command) {
        record Result(AppPrincipal principal, IdentityError error) {
        }
        String loginId = command.loginId().trim().toLowerCase(Locale.ROOT);
        throttle.check("login:" + command.clientIp() + ":" + loginId);
        // Exception dilempar di luar transaksi supaya hitungan gagal login tetap tersimpan
        Result result = transaction.execute(status -> {
            User user = users.findForUpdateByLoginId(loginId).orElse(null);
            boolean matches = PasswordPolicy.fitsEncoder(command.password())
                    && encoder.matches(command.password(), user == null ? dummyHash : user.getPasswordHash());
            Instant now = Instant.now();
            if (user == null || !user.isActive() || user.isLocked(now)) {
                auditLogin(user, "LOGIN_REJECTED");
                return new Result(null, IdentityError.INVALID_CREDENTIALS);
            }
            if (!matches) {
                user.recordFailedLogin(properties.maxFailedAttempts(), properties.lockDuration(), now);
                auditLogin(user, "LOGIN_FAILED");
                return new Result(null, IdentityError.INVALID_CREDENTIALS);
            }
            user.recordSuccessfulLogin();
            String deviceHash = DeviceKey.hash(command.deviceKey());
            if (isBlockedByActiveSession(user, deviceHash)) {
                auditLogin(user, "LOGIN_BLOCKED_ACTIVE_SESSION");
                return new Result(null, IdentityError.SESSION_ALREADY_ACTIVE);
            }
            sessions.end(user);
            user.bindSession(command.sessionId(), deviceHash);
            devices.register(user, deviceHash, command.platform(), command.model());
            auditLogin(user, "LOGIN_SUCCESS");
            return new Result(AppPrincipal.from(user, permissions), null);
        });
        if (result.error() != null) {
            throw new IdentityException(result.error(), "Login rejected");
        }
        return result.principal();
    }

    /** Login ulang dari device yang sama (misalnya aplikasi dipasang ulang) tetap diizinkan. */
    private boolean isBlockedByActiveSession(User user, String deviceHash) {
        if (properties.onSessionConflict() == SessionConflict.REPLACE) {
            return false;
        }
        if (deviceHash != null && deviceHash.equals(user.getActiveDeviceHash())) {
            return false;
        }
        return sessions.hasLiveSession(user);
    }

    private void auditLogin(User user, String action) {
        var id = user == null ? null : user.getId();
        audit.record(id, action, "app_user", id);
    }
}
