package com.solvrae.workforcemanagement.organization.internal.division.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.division.domain.Division;
import com.solvrae.workforcemanagement.organization.internal.division.domain.DivisionRepository;
import com.solvrae.workforcemanagement.organization.internal.division.query.DivisionView;

@Component
@RequiredArgsConstructor
public class UpdateDivisionUseCase {
    private final DivisionRepository repository;
    private final AuditTrail audit;

    @Transactional
    public DivisionView execute(UUID actorId, UUID id, String name, boolean active) {
        Division found = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Division " + id));
        DivisionView before = DivisionView.from(found);
        found.update(name.trim(), active);
        DivisionView after = DivisionView.from(found);
        audit.record(actorId, "DIVISION_UPDATED", "division", id, before, after, null);
        return after;
    }
}
