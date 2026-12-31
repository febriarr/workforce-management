package com.solvrae.workforcemanagement.organization.internal.clientcompany.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.audit.AuditTrail;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompany;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompanyRepository;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.query.ClientCompanyView;

@Component
@RequiredArgsConstructor
public class CreateClientCompanyUseCase {
    public record Command(String code, String name) {
    }

    private final ClientCompanyRepository repository;
    private final AuditTrail audit;

    @Transactional
    public ClientCompanyView execute(UUID actorId, Command command) {
        ClientCompany saved = repository.save(new ClientCompany(command.code().trim(), command.name().trim()));
        ClientCompanyView view = ClientCompanyView.from(saved);
        audit.record(actorId, "CLIENT_COMPANY_CREATED", "client_company", saved.getId(), null, view, null);
        return view;
    }
}
