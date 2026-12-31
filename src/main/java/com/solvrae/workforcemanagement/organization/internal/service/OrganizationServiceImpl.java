package com.solvrae.workforcemanagement.organization.internal.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.solvrae.workforcemanagement.organization.OrganizationService;
import com.solvrae.workforcemanagement.organization.internal.query.OrganizationQueries;

/** Hanya meneruskan ke use case atau query. Logika bisnis tidak ditaruh di sini. */
@Service
@RequiredArgsConstructor
class OrganizationServiceImpl implements OrganizationService {
    private final OrganizationQueries queries;

    @Override
    public boolean departmentExists(UUID departmentId) {
        return queries.departmentExists(departmentId);
    }

    @Override
    public boolean divisionExists(UUID divisionId) {
        return queries.divisionExists(divisionId);
    }
}
