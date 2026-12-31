package com.solvrae.workforcemanagement.organization.internal.division.query;

import java.util.UUID;
import com.solvrae.workforcemanagement.organization.internal.division.domain.Division;

public record DivisionView(UUID id, UUID departmentId, String name, boolean active) {
    public static DivisionView from(Division d) {
        return new DivisionView(d.getId(), d.getDepartmentId(), d.getName(), d.isActive());
    }
}
