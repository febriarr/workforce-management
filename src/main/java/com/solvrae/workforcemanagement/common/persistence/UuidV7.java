package com.solvrae.workforcemanagement.common.persistence;

import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.UUID;

/** UUID versi 7 (RFC 9562), untuk baris yang ditulis tanpa JPA. Entity memakai generator Hibernate. */
public final class UuidV7 {
    private static final SecureRandom RANDOM = new SecureRandom();

    private UuidV7() {
    }

    public static UUID next() {
        byte[] random = new byte[10];
        RANDOM.nextBytes(random);
        ByteBuffer buffer = ByteBuffer.wrap(random);
        long high = (System.currentTimeMillis() << 16) | 0x7000L | (buffer.getShort() & 0x0FFFL);
        long low = (buffer.getLong() & 0x3FFFFFFFFFFFFFFFL) | 0x8000000000000000L;
        return new UUID(high, low);
    }
}
