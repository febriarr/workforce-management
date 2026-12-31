package com.solvrae.workforcemanagement.organization.internal;

import java.math.BigDecimal;
import java.util.UUID;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompany;
import com.solvrae.workforcemanagement.organization.internal.domain.Department;
import com.solvrae.workforcemanagement.organization.internal.domain.Division;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSite;

public final class OrganizationViews {
    public record ClientCompanyView(UUID id, String code, String name, boolean active) {
        public static ClientCompanyView from(ClientCompany c) {
            return new ClientCompanyView(c.getId(), c.getCode(), c.getName(), c.isActive());
        }
    }

    public record WorkSiteView(UUID id, UUID clientCompanyId, String name, BigDecimal latitude, BigDecimal longitude,
            int radiusM, String timezone, boolean active) {
        public static WorkSiteView from(WorkSite s) {
            return new WorkSiteView(s.getId(), s.getClientCompanyId(), s.getName(), s.getLatitude(), s.getLongitude(),
                    s.getRadiusM(), s.getTimezone(), s.isActive());
        }
    }

    public record DepartmentView(UUID id, UUID clientCompanyId, String name, boolean active) {
        public static DepartmentView from(Department d) {
            return new DepartmentView(d.getId(), d.getClientCompanyId(), d.getName(), d.isActive());
        }
    }

    public record DivisionView(UUID id, UUID departmentId, String name, boolean active) {
        public static DivisionView from(Division d) {
            return new DivisionView(d.getId(), d.getDepartmentId(), d.getName(), d.isActive());
        }
    }

    private OrganizationViews() {
    }
}
