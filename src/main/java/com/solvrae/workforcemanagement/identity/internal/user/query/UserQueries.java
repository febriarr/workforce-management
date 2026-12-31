package com.solvrae.workforcemanagement.identity.internal.user.query;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.solvrae.workforcemanagement.common.exception.ResourceNotFoundException;
import com.solvrae.workforcemanagement.common.web.PageResponse;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserScopeRepository;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserQueries {
    private final UserRepository users;
    private final UserScopeRepository scopes;

    public PageResponse<UserView> list(int page, int size) {
        // UUIDv7 terurut waktu, jadi urut id sama dengan urut dibuat
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100), Sort.by("id"));
        return PageResponse.from(users.findAll(pageable), UserView::from);
    }

    public UserView get(UUID id) {
        return users.findById(id).map(UserView::from)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id));
    }

    public ScopeView scopes(UUID id) {
        return ScopeView.from(scopes.findByUserId(id));
    }
}
