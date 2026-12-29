package com.solvrae.workforcemanagement.identity.internal.auth;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.IdentityError;
import com.solvrae.workforcemanagement.identity.internal.IdentityException;
import com.solvrae.workforcemanagement.identity.internal.domain.User;
import com.solvrae.workforcemanagement.identity.internal.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.security.AccountThrottle;
import com.solvrae.workforcemanagement.identity.internal.security.SecurityProperties;

/** Setelah password diganti, user harus login ulang. */
@Component
public class ChangePasswordUseCase {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final SecurityProperties properties;
    private final AccountThrottle throttle;
    private final AuditTrail audit;
    private final TransactionTemplate transaction;

    public ChangePasswordUseCase(UserRepository users, PasswordEncoder encoder, SecurityProperties properties,
            AccountThrottle throttle, AuditTrail audit, PlatformTransactionManager transactionManager) {
        this.users = users;
        this.encoder = encoder;
        this.properties = properties;
        this.throttle = throttle;
        this.audit = audit;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    public void execute(UUID userId, String currentPassword, String newPassword) {
        throttle.check("password:" + userId);
        IdentityError error = transaction.execute(status -> {
            User user = users.findForUpdateById(userId).orElseThrow();
            if (user.isLocked(Instant.now()) || !PasswordPolicy.fitsEncoder(currentPassword)
                    || !encoder.matches(currentPassword, user.getPasswordHash())) {
                user.recordFailedLogin(properties.maxFailedAttempts(), properties.lockDuration(), Instant.now());
                return IdentityError.INVALID_CREDENTIALS;
            }
            PasswordPolicy.validate(newPassword);
            if (currentPassword.equals(newPassword)) {
                return IdentityError.WEAK_PASSWORD;
            }
            user.changePassword(encoder.encode(newPassword), false);
            user.clearSession();
            audit.record(userId, "PASSWORD_CHANGED", "app_user", userId);
            return null;
        });
        if (error != null) {
            throw new IdentityException(error, "Password change rejected");
        }
    }
}
