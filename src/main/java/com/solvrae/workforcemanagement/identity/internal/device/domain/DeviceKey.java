package com.solvrae.workforcemanagement.identity.internal.device.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Device key mentah tidak disimpan, hanya hash SHA-256. */
public final class DeviceKey {
    private DeviceKey() {
    }

    public static String hash(String deviceKey) {
        if (deviceKey == null || deviceKey.isBlank()) {
            return null;
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(deviceKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
