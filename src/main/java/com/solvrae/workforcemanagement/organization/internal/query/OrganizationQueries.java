package com.solvrae.workforcemanagement.organization.internal.query;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.ClientCompanyView;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.DepartmentView;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.DivisionView;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.WorkSiteView;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompanyRepository;
import com.solvrae.workforcemanagement.organization.internal.domain.DepartmentRepository;
import com.solvrae.workforcemanagement.organization.internal.domain.DivisionRepository;
import com.solvrae.workforcemanagement.organization.internal.domain.WorkSiteRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrganizationQueries {
    private static final Sort BY_NAME = Sort.by("name");

    private final ClientCompanyRepository companies;
    private final WorkSiteRepository sites;
    private final DepartmentRepository departments;
    private final DivisionRepository divisions;

    public List<ClientCompanyView> clientCompanies() {
        return companies.findAll(BY_NAME).stream().map(ClientCompanyView::from).toList();
    }

    public List<WorkSiteView> workSites(UUID clientCompanyId) {
        return sites.findByClientCompanyId(clientCompanyId, BY_NAME).stream().map(WorkSiteView::from).toList();
    }

    public List<DepartmentView> departments(UUID clientCompanyId) {
        return departments.findByClientCompanyId(clientCompanyId, BY_NAME).stream().map(DepartmentView::from)
                .toList();
    }

    public List<DivisionView> divisions(UUID departmentId) {
        return divisions.findByDepartmentId(departmentId, BY_NAME).stream().map(DivisionView::from).toList();
    }

    public boolean departmentExists(UUID departmentId) {
        return departments.existsById(departmentId);
    }

    public boolean divisionExists(UUID divisionId) {
        return divisions.existsById(divisionId);
    }
}
