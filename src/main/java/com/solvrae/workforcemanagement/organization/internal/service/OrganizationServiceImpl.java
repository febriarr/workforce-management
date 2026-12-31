package com.solvrae.workforcemanagement.organization.internal.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.solvrae.workforcemanagement.organization.OrganizationService;
import com.solvrae.workforcemanagement.organization.internal.department.query.DepartmentQueries;
import com.solvrae.workforcemanagement.organization.internal.division.query.DivisionQueries;

/** Hanya meneruskan ke use case atau query. Logika bisnis tidak ditaruh di sini. */
@Service
@RequiredArgsConstructor
class OrganizationServiceImpl implements OrganizationService {
    private final DepartmentQueries departments;
    private final DivisionQueries divisions;

    @Override
    public boolean departmentExists(UUID departmentId) {
        return departments.exists(departmentId);
    }

    @Override
    public boolean divisionExists(UUID divisionId) {
        return divisions.exists(divisionId);
    }
}
