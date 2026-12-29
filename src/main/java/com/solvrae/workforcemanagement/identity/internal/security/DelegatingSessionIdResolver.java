package com.solvrae.workforcemanagement.identity.internal.security;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.session.web.http.HttpSessionIdResolver;

/** Web memakai cookie, mobile memakai header X-Auth-Token. Request mobile tidak pernah membaca cookie. */
@RequiredArgsConstructor
class DelegatingSessionIdResolver implements HttpSessionIdResolver {
    private final HttpSessionIdResolver web;
    private final HttpSessionIdResolver mobile;

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        return pick(request).resolveSessionIds(request);
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        pick(request).setSessionId(request, response, sessionId);
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        pick(request).expireSession(request, response);
    }

    private HttpSessionIdResolver pick(HttpServletRequest request) {
        return ClientType.isMobile(request) ? mobile : web;
    }
}
