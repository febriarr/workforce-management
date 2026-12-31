package com.solvrae.workforcemanagement.identity.internal.auth.web;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.solvrae.workforcemanagement.identity.internal.auth.usecase.ChangePasswordUseCase;
import com.solvrae.workforcemanagement.identity.internal.auth.usecase.LoginUseCase;
import com.solvrae.workforcemanagement.identity.internal.auth.usecase.LogoutUseCase;
import com.solvrae.workforcemanagement.identity.internal.device.domain.UserDevice;
import com.solvrae.workforcemanagement.identity.internal.security.AppPrincipal;
import com.solvrae.workforcemanagement.identity.internal.security.ClientType;
import com.solvrae.workforcemanagement.identity.internal.security.SecurityProperties;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    public record LoginRequest(@NotBlank @Size(max = 50) String loginId, @NotBlank @Size(max = 200) String password,
            @Size(max = 100) String deviceKey, UserDevice.Platform platform, @Size(max = 100) String model) {
        @Override
        public String toString() {
            return "LoginRequest[***]";
        }
    }

    public record ChangePasswordRequest(@NotBlank @Size(max = 200) String currentPassword,
            @NotBlank @Size(max = 200) String newPassword) {
        @Override
        public String toString() {
            return "ChangePasswordRequest[***]";
        }
    }

    public record Me(UUID id, UUID employeeId, String loginId, Set<String> roles, Set<String> permissions,
            boolean mustChangePassword) {
        static Me from(AppPrincipal p) {
            return new Me(p.userId(), p.employeeId(), p.loginId(), p.roles(), p.permissions(),
                    p.mustChangePassword());
        }
    }

    public record Csrf(String headerName, String token) {
    }

    private final LoginUseCase login;
    private final LogoutUseCase logout;
    private final ChangePasswordUseCase changePassword;
    private final SecurityContextRepository contexts;
    private final CsrfTokenRepository csrfTokens;
    private final SecurityProperties properties;

    @GetMapping("/csrf")
    public Csrf csrf(CsrfToken token) {
        return new Csrf(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/login")
    public Me login(@Valid @RequestBody LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        // Session baru dibuat untuk setiap login untuk mencegah session fixation
        HttpSession session = request.getSession(true);
        boolean mobile = ClientType.isMobile(request);
        var platform = body.platform() != null ? body.platform()
                : mobile ? UserDevice.Platform.UNKNOWN : UserDevice.Platform.WEB;
        AppPrincipal principal;
        try {
            principal = login.execute(new LoginUseCase.Command(body.loginId(), body.password(), body.deviceKey(),
                    platform, body.model(), session.getId(), request.getRemoteAddr()));
        } catch (RuntimeException ex) {
            session.invalidate();
            throw ex;
        }
        Duration timeout = principal.isLongSessionAllowed()
                ? properties.sessionTimeout() : properties.adminSessionTimeout();
        session.setMaxInactiveInterval(Math.toIntExact(timeout.toSeconds()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(principal.toAuthentication());
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        if (!mobile) {
            csrfTokens.saveToken(null, request, response);
        }
        return Me.from(principal);
    }

    @GetMapping("/me")
    public Me me(@AuthenticationPrincipal AppPrincipal principal) {
        return Me.from(principal);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AppPrincipal principal, HttpServletRequest request) {
        logout.execute(principal.userId());
        endSession(request);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AppPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest body, HttpServletRequest request) {
        changePassword.execute(principal.userId(),
                new ChangePasswordUseCase.Command(body.currentPassword(), body.newPassword()));
        endSession(request);
    }

    private void endSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
