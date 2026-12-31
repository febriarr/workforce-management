package com.solvrae.workforcemanagement.organization.internal.division.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.division.domain.Division;
import com.solvrae.workforcemanagement.organization.internal.division.domain.DivisionRepository;
import com.solvrae.workforcemanagement.organization.internal.division.query.DivisionView;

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
