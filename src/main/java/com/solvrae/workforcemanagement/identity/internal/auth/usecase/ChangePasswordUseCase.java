package com.solvrae.workforcemanagement.identity.internal.auth.usecase;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.identity.internal.IdentityError;
import com.solvrae.workforcemanagement.identity.internal.IdentityException;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;
import com.solvrae.workforcemanagement.identity.internal.security.AccountThrottle;
import com.solvrae.workforcemanagement.identity.internal.security.SecurityProperties;
import com.solvrae.workforcemanagement.identity.internal.user.domain.User;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

/** Setelah password diganti, user harus login ulang. */
@Component
public class ChangePasswordUseCase {
    public record Command(String currentPassword, String newPassword) {
        @Override
        public String toString() {
            return "Command[***]";
        }
    }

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

    public void execute(UUID userId, Command command) {
        throttle.check("password:" + userId);
        IdentityError error = transaction.execute(status -> {
            User user = users.findForUpdateById(userId).orElseThrow();
            if (user.isLocked(Instant.now()) || !PasswordPolicy.fitsEncoder(command.currentPassword())
                    || !encoder.matches(command.currentPassword(), user.getPasswordHash())) {
                user.recordFailedLogin(properties.maxFailedAttempts(), properties.lockDuration(), Instant.now());
                return IdentityError.INVALID_CREDENTIALS;
            }
            PasswordPolicy.validate(command.newPassword());
            if (command.currentPassword().equals(command.newPassword())) {
                return IdentityError.WEAK_PASSWORD;
            }
            user.changePassword(encoder.encode(command.newPassword()), false);
            user.clearSession();
            audit.record(userId, "PASSWORD_CHANGED", "app_user", userId);
            return null;
        });
        if (error != null) {
            throw new IdentityException(error, "Password change rejected");
        }
    }
}
