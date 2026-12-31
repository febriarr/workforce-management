package com.solvrae.workforcemanagement;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint bisnis tanpa @PreAuthorize menggagalkan build. Semua controller ditemukan otomatis. */
class EndpointSecurityTests {
    /** Endpoint autentikasi diatur lewat SecurityConfig, bukan permission. */
    private static final String EXEMPT = "AuthController";

    @Test
    void everyBusinessEndpointDeclaresAPermission() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        var candidates = scanner.findCandidateComponents(getClass().getPackageName());
        assertFalse(candidates.isEmpty());

        List<String> missing = new ArrayList<>();
        for (var candidate : candidates) {
            Class<?> controller = Class.forName(candidate.getBeanClassName());
            if (controller.getSimpleName().equals(EXEMPT)) {
                continue;
            }
            for (Method method : controller.getDeclaredMethods()) {
                if (AnnotatedElementUtils.hasAnnotation(method, RequestMapping.class)
                        && method.getAnnotation(PreAuthorize.class) == null) {
                    missing.add(controller.getSimpleName() + "." + method.getName());
                }
            }
        }
        assertEquals(List.of(), missing);
    }
}
