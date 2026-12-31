package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.DivisionView;
import com.solvrae.workforcemanagement.organization.internal.domain.Division;
import com.solvrae.workforcemanagement.organization.internal.domain.DivisionRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CreateDivisionUseCase {
    private final DivisionRepository repository;
    private final AuditTrail audit;

    @Transactional
    public DivisionView execute(UUID actorId, UUID departmentId, String name) {
        Division saved = repository.save(new Division(departmentId, name.trim()));
        DivisionView view = DivisionView.from(saved);
        audit.record(actorId, "DIVISION_CREATED", "division", saved.getId(), null, view, null);
        return view;
    }
}
