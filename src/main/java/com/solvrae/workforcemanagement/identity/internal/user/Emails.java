package com.solvrae.workforcemanagement.identity.internal.user;

import java.util.Locale;

/** Email opsional: string kosong disimpan sebagai null. */
final class Emails {
    private Emails() {
    }

    static String normalize(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
