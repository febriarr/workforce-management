package com.solvrae.workforcemanagement.organization.internal.clientcompany.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompany;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompanyRepository;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.query.ClientCompanyView;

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
