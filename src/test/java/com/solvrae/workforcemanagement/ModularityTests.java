package com.solvrae.workforcemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {
    @Test
    void moduleBoundariesAreRespected() {
        ApplicationModules.of(WorkforceManagementApplication.class).verify();
    }
}
