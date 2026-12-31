package com.solvrae.workforcemanagement.organization.internal.clientcompany.query;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.organization.internal.clientcompany.domain.ClientCompanyRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ClientCompanyQueries {
    private static final Sort BY_NAME = Sort.by("name");

    private final ClientCompanyRepository repository;

    public List<ClientCompanyView> list() {
        return repository.findAll(BY_NAME).stream().map(ClientCompanyView::from).toList();
    }
}
