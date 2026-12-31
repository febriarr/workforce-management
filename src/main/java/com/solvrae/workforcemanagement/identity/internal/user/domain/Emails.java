package com.solvrae.workforcemanagement.identity.internal.user.domain;

import java.util.Locale;

/** Email opsional: string kosong disimpan sebagai null. */
public final class Emails {
    private Emails() {
    }

    public static String normalize(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
