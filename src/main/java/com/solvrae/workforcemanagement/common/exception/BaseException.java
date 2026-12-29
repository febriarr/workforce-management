package com.solvrae.workforcemanagement.common.exception;


/**
 * Induk semua exception bisnis.
 * Hanya {@link ErrorCode#publicMessage()} yang dikirim ke user.
 * {@code internalDetail} hanya masuk log, jadi jangan isi dengan password atau token.
 */
public abstract class BaseException extends RuntimeException {
    private final transient ErrorCode errorCode;

    protected BaseException(ErrorCode errorCode, String internalDetail) {
        this(errorCode, internalDetail, null);
    }

    protected BaseException(ErrorCode errorCode, String internalDetail, Throwable cause) {
        super(internalDetail, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
