package com.solvrae.workforcemanagement.organization.internal.department.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.department.domain.Department;
import com.solvrae.workforcemanagement.organization.internal.department.domain.DepartmentRepository;
import com.solvrae.workforcemanagement.organization.internal.department.query.DepartmentView;

@Component
@RequiredArgsConstructor
public class UpdateDepartmentUseCase {
    private final DepartmentRepository repository;
    private final AuditTrail audit;

    @Transactional
    public DepartmentView execute(UUID actorId, UUID id, String name, boolean active) {
        Department found = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + id));
        DepartmentView before = DepartmentView.from(found);
        found.update(name.trim(), active);
        DepartmentView after = DepartmentView.from(found);
        audit.record(actorId, "DEPARTMENT_UPDATED", "department", id, before, after, null);
        return after;
    }
}
