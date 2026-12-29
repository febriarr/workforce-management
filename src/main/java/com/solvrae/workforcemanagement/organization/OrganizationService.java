package com.solvrae.workforcemanagement.organization;

import java.util.UUID;

/** API publik modul organization. Isi hanya yang dipakai modul lain. */
public interface OrganizationService {
    boolean departmentExists(UUID departmentId);

    boolean divisionExists(UUID divisionId);
}
