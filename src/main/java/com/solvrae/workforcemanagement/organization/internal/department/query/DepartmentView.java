package com.solvrae.workforcemanagement.organization.internal.department.query;

import java.util.UUID;
import com.solvrae.workforcemanagement.organization.internal.department.domain.Department;

public record DepartmentView(UUID id, UUID clientCompanyId, String name, boolean active) {
    public static DepartmentView from(Department d) {
        return new DepartmentView(d.getId(), d.getClientCompanyId(), d.getName(), d.isActive());
    }
}
