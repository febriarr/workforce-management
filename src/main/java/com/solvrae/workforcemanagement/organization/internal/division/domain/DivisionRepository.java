package com.solvrae.workforcemanagement.organization.internal.division.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DivisionRepository extends JpaRepository<Division, UUID> {
    List<Division> findByDepartmentId(UUID departmentId, Sort sort);
}
