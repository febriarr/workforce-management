package com.solvrae.workforcemanagement.identity.internal.security;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.filter.OncePerRequestFilter;
import com.solvrae.workforcemanagement.common.web.ErrorResponseWriter;
import com.solvrae.workforcemanagement.identity.internal.IdentityError;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

/**
 * Memuat ulang user di setiap request, sehingga perubahan status, role, dan permission langsung berlaku.
 * Session yang bukan session aktif milik user ditolak. Sengaja bukan bean supaya tidak terdaftar dua kali.
 */
@RequiredArgsConstructor
class PrincipalRefreshFilter extends OncePerRequestFilter {
    private final UserRepository users;
    private final PermissionRepository permissions;
    private final TransactionTemplate transaction;
    private final ErrorResponseWriter errors;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current != null && current.getPrincipal() instanceof AppPrincipal principal) {
            HttpSession session = request.getSession(false);
            AppPrincipal fresh = session == null ? null : transaction.execute(status ->
                    users.findById(principal.userId())
                            .filter(user -> user.isActive() && session.getId().equals(user.getActiveSessionId()))
                            .map(user -> AppPrincipal.from(user, permissions))
                            .orElse(null));
            if (fresh == null) {
                SecurityContextHolder.clearContext();
                if (session != null) {
                    session.invalidate();
                }
            } else {
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(fresh.toAuthentication());
                SecurityContextHolder.setContext(context);
                if (fresh.mustChangePassword() && !request.getServletPath().startsWith("/api/v1/auth/")) {
                    errors.write(response, IdentityError.PASSWORD_CHANGE_REQUIRED);
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
