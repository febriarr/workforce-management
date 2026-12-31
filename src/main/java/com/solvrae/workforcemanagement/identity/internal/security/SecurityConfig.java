package com.solvrae.workforcemanagement.identity.internal.security;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.HeaderHttpSessionIdResolver;
import org.springframework.session.web.http.HttpSessionIdResolver;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.solvrae.workforcemanagement.common.exception.CommonError;
import com.solvrae.workforcemanagement.common.web.ErrorResponseWriter;
import com.solvrae.workforcemanagement.identity.internal.role.domain.PermissionRepository;
import com.solvrae.workforcemanagement.identity.internal.user.domain.UserRepository;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityProperties properties,
            UserRepository users, PermissionRepository permissions, PlatformTransactionManager transactionManager,
            ErrorResponseWriter errors, CsrfTokenRepository csrfTokens, SecurityContextRepository contexts)
            throws Exception {
        var limiter = new LoginRateLimiter(properties.ipRequestsPerMinute(), Clock.systemUTC());
        var refresh = new PrincipalRefreshFilter(users, permissions,
                new TransactionTemplate(transactionManager), errors);

        http
                .cors(cors -> cors.configurationSource(corsSource(properties)))
                // Aman diabaikan untuk mobile: cookie tidak dibaca, dan header kustom butuh preflight CORS
                .csrf(csrf -> csrf.csrfTokenRepository(csrfTokens)
                        .ignoringRequestMatchers(ClientType::isMobile))
                .securityContext(context -> context.securityContextRepository(contexts))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/csrf", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers("/actuator/modulith").hasAuthority("system:read")
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint((request, response, ex) ->
                                errors.write(response, CommonError.UNAUTHENTICATED))
                        .accessDeniedHandler((request, response, ex) ->
                                errors.write(response, CommonError.FORBIDDEN)))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .addFilterBefore(new LoginRateLimitFilter(limiter, errors), CsrfFilter.class)
                .addFilterAfter(refresh, SecurityContextHolderFilter.class);
        return http.build();
    }

    private CorsConfigurationSource corsSource(SecurityProperties properties) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(properties.allowedOrigins());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        cors.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN", "X-XSRF-TOKEN", "X-Auth-Token", ClientType.HEADER));
        cors.setExposedHeaders(List.of("X-Auth-Token"));
        cors.setAllowCredentials(true);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository(SecurityProperties properties) {
        var repository = new CookieCsrfTokenRepository();
        repository.setCookieCustomizer(cookie -> cookie.secure(properties.cookieSecure()).sameSite("Lax"));
        return repository;
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    HttpSessionIdResolver httpSessionIdResolver(SecurityProperties properties) {
        var serializer = new DefaultCookieSerializer();
        serializer.setCookieName("SESSION");
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(properties.cookieSecure());
        serializer.setSameSite("Lax");
        // Cookie bertahan setelah browser ditutup; kedaluwarsa sebenarnya diatur timeout session di server
        serializer.setCookieMaxAge(Math.toIntExact(Duration.ofDays(365).toSeconds()));
        var web = new CookieHttpSessionIdResolver();
        web.setCookieSerializer(serializer);
        return new DelegatingSessionIdResolver(web, HeaderHttpSessionIdResolver.xAuthToken());
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** Login ditangani LoginUseCase. Bean ini mencegah Spring Boot membuat user bawaan. */
    @Bean
    AuthenticationManager authenticationManager() {
        return authentication -> {
            throw new ProviderNotFoundException("Use LoginUseCase");
        };
    }
}
