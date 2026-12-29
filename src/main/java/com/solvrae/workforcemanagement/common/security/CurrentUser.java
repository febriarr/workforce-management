package com.solvrae.workforcemanagement.common.security;

import java.util.Set;
import java.util.UUID;

/**
 * User yang sedang login. Modul lain memakainya lewat {@code @AuthenticationPrincipal CurrentUser}
 * tanpa bergantung pada modul identity.
 */
public interface CurrentUser {
    UUID userId();

    /** Null untuk akun yang bukan karyawan, misalnya kepala divisi dari perusahaan klien. */
    UUID employeeId();

    String loginId();

    Set<String> roles();

    Set<String> permissions();
}
