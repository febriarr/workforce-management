package com.solvrae.workforcemanagement.common.exception;

import org.springframework.http.HttpStatus;

/** Kontrak kode error. Setiap modul membuat enum sendiri yang mengimplementasikan interface ini. */
public interface ErrorCode {
    String code();
    HttpStatus status();
    /** Pesan yang aman ditampilkan ke user. */
    String publicMessage();
}
