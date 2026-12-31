package com.solvrae.workforcemanagement.identity.internal.auth.domain;

import java.nio.charset.StandardCharsets;
import com.solvrae.workforcemanagement.identity.internal.IdentityError;
import com.solvrae.workforcemanagement.identity.internal.IdentityException;

public final class PasswordPolicy {
    /** BCrypt hanya memproses 72 byte pertama. */
    public static final int MAX_BYTES = 72;

    private PasswordPolicy() {
    }

    public static boolean fitsEncoder(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }

    public static void validate(String password) {
        boolean valid = password != null
                && password.length() >= 12
                && fitsEncoder(password)
                && password.chars().anyMatch(Character::isLetter)
                && password.chars().anyMatch(Character::isDigit);
        if (!valid) {
            throw new IdentityException(IdentityError.WEAK_PASSWORD, "Password rejected by policy");
        }
    }
}
