package com.solvrae.workforcemanagement.organization.internal.department.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.department.domain.Department;
import com.solvrae.workforcemanagement.organization.internal.department.domain.DepartmentRepository;
import com.solvrae.workforcemanagement.organization.internal.department.query.DepartmentView;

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
