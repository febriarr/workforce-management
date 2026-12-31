package com.solvrae.workforcemanagement.organization.internal.worksite.query;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.organization.internal.worksite.domain.WorkSiteRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WorkSiteQueries {
    private static final Sort BY_NAME = Sort.by("name");

    private final WorkSiteRepository repository;

    public List<WorkSiteView> list(UUID clientCompanyId) {
        return repository.findByClientCompanyId(clientCompanyId, BY_NAME).stream().map(WorkSiteView::from).toList();
    }
}
