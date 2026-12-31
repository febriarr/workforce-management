package com.solvrae.workforcemanagement.organization.internal.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    List<Department> findByClientCompanyId(UUID clientCompanyId, Sort sort);
}
