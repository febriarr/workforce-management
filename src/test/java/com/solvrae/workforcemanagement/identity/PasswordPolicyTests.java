package com.solvrae.workforcemanagement.identity;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.solvrae.workforcemanagement.identity.internal.IdentityException;
import com.solvrae.workforcemanagement.identity.internal.auth.domain.PasswordPolicy;

class PasswordPolicyTests {
    @Test
    void acceptsAStrongPassword() {
        assertDoesNotThrow(() -> PasswordPolicy.validate("Sup3rSecretValue"));
    }

    @Test
    void rejectsShortNumberlessOrOversizedPasswords() {
        assertThrows(IdentityException.class, () -> PasswordPolicy.validate("abc123"));
        assertThrows(IdentityException.class, () -> PasswordPolicy.validate("onlyletterspassword"));
        assertThrows(IdentityException.class, () -> PasswordPolicy.validate("a1".repeat(40)));
    }
}
