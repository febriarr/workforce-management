package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.DepartmentView;
import com.solvrae.workforcemanagement.organization.internal.domain.Department;
import com.solvrae.workforcemanagement.organization.internal.domain.DepartmentRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
