package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.ClientCompanyView;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompany;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompanyRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UpdateClientCompanyUseCase {
    private final ClientCompanyRepository repository;
    private final AuditTrail audit;

    @Transactional
    public ClientCompanyView execute(UUID actorId, UUID id, String name, boolean active) {
        ClientCompany found = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ClientCompany " + id));
        ClientCompanyView before = ClientCompanyView.from(found);
        found.update(name.trim(), active);
        ClientCompanyView after = ClientCompanyView.from(found);
        audit.record(actorId, "CLIENT_COMPANY_UPDATED", "client_company", id, before, after, null);
        return after;
    }
}
