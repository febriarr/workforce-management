package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.DepartmentView;
import com.solvrae.workforcemanagement.organization.internal.domain.Department;
import com.solvrae.workforcemanagement.organization.internal.domain.DepartmentRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CreateDepartmentUseCase {
    private final DepartmentRepository repository;
    private final AuditTrail audit;

    @Transactional
    public DepartmentView execute(UUID actorId, UUID clientCompanyId, String name) {
        Department saved = repository.save(new Department(clientCompanyId, name.trim()));
        DepartmentView view = DepartmentView.from(saved);
        audit.record(actorId, "DEPARTMENT_CREATED", "department", saved.getId(), null, view, null);
        return view;
    }
}
