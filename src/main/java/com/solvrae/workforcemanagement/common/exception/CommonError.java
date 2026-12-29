package com.solvrae.workforcemanagement.common.exception;

import org.springframework.http.HttpStatus;

public enum CommonError implements ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Data yang dikirim tidak valid"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Permintaan tidak dapat diproses"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Silakan login terlebih dahulu"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Kamu tidak memiliki akses"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Data tidak ditemukan"),
    CONFLICT(HttpStatus.CONFLICT, "Data bentrok dengan data yang sudah ada"),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Terlalu banyak percobaan, coba lagi nanti"),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada sistem");

    private final HttpStatus status;
    private final String publicMessage;

    CommonError(HttpStatus status, String publicMessage) {
        this.status = status;
        this.publicMessage = publicMessage;
    }

    @Override public String code() { return name(); }
    @Override public HttpStatus status() { return status; }
    @Override public String publicMessage() { return publicMessage; }
}
