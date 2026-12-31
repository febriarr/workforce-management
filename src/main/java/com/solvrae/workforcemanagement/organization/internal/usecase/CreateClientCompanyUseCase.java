package com.solvrae.workforcemanagement.organization.internal.usecase;

import lombok.RequiredArgsConstructor;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.OrganizationViews.ClientCompanyView;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompany;
import com.solvrae.workforcemanagement.organization.internal.domain.ClientCompanyRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CreateClientCompanyUseCase {
    private final ClientCompanyRepository repository;
    private final AuditTrail audit;

    @Transactional
    public ClientCompanyView execute(UUID actorId, String code, String name) {
        ClientCompany saved = repository.save(new ClientCompany(code.trim(), name.trim()));
        ClientCompanyView view = ClientCompanyView.from(saved);
        audit.record(actorId, "CLIENT_COMPANY_CREATED", "client_company", saved.getId(), null, view, null);
        return view;
    }
}
