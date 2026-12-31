package com.solvrae.workforcemanagement.organization.internal.worksite.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkSiteRepository extends JpaRepository<WorkSite, UUID> {
    List<WorkSite> findByClientCompanyId(UUID clientCompanyId, Sort sort);
}
