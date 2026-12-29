package com.solvrae.workforcemanagement.identity.internal;

import org.springframework.http.HttpStatus;
import com.solvrae.workforcemanagement.common.exception.ErrorCode;

public enum IdentityError implements ErrorCode {
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Username atau password salah"),
    SESSION_ALREADY_ACTIVE(HttpStatus.CONFLICT, "Akun sedang aktif di perangkat lain"),
    PASSWORD_CHANGE_REQUIRED(HttpStatus.FORBIDDEN, "Ganti password terlebih dahulu"),
    WEAK_PASSWORD(HttpStatus.BAD_REQUEST, "Password minimal 12 karakter, berisi huruf dan angka, dan berbeda dari password lama");

    private final HttpStatus status;
    private final String publicMessage;

    IdentityError(HttpStatus status, String publicMessage) {
        this.status = status;
        this.publicMessage = publicMessage;
    }

    @Override public String code() { return name(); }
    @Override public HttpStatus status() { return status; }
    @Override public String publicMessage() { return publicMessage; }
}
