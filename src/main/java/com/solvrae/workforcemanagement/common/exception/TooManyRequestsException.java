package com.solvrae.workforcemanagement.common.exception;

public class TooManyRequestsException extends BaseException {
    public TooManyRequestsException(String internalDetail) {
        super(CommonError.TOO_MANY_REQUESTS, internalDetail);
    }
}
