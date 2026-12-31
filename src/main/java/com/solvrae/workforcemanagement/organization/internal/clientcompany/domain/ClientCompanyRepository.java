package com.solvrae.workforcemanagement.organization.internal.clientcompany.domain;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientCompanyRepository extends JpaRepository<ClientCompany, UUID> {
}
