package com.solvrae.workforcemanagement.organization.internal.department.query;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.organization.internal.department.domain.DepartmentRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DepartmentQueries {
    private static final Sort BY_NAME = Sort.by("name");

    private final DepartmentRepository repository;

    public List<DepartmentView> list(UUID clientCompanyId) {
        return repository.findByClientCompanyId(clientCompanyId, BY_NAME).stream().map(DepartmentView::from).toList();
    }

    public boolean exists(UUID id) {
        return repository.existsById(id);
    }
}
