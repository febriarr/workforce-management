package com.solvrae.workforcemanagement.common.security;

import java.util.List;

/** Setiap modul mendaftarkan permission miliknya lewat satu bean yang mengimplementasikan interface ini. */
public interface PermissionProvider {
    List<PermissionDefinition> permissions();
}
