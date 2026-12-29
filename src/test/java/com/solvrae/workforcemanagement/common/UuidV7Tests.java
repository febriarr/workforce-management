package com.solvrae.workforcemanagement.common;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import com.solvrae.workforcemanagement.common.persistence.UuidV7;

class UuidV7Tests {
    @Test
    void carriesVersionVariantAndTimestamp() {
        long before = System.currentTimeMillis();
        UUID id = UuidV7.next();
        long after = System.currentTimeMillis();

        assertEquals(7, id.version());
        assertEquals(2, id.variant());
        long timestamp = id.getMostSignificantBits() >>> 16;
        assertTrue(timestamp >= before && timestamp <= after);
    }
}
