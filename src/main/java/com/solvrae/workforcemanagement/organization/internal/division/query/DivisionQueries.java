package com.solvrae.workforcemanagement.organization.internal.division.query;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.organization.internal.division.domain.DivisionRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DivisionQueries {
    private static final Sort BY_NAME = Sort.by("name");

    private final DivisionRepository repository;

    public List<DivisionView> list(UUID departmentId) {
        return repository.findByDepartmentId(departmentId, BY_NAME).stream().map(DivisionView::from).toList();
    }

    public boolean exists(UUID id) {
        return repository.existsById(id);
    }
}
