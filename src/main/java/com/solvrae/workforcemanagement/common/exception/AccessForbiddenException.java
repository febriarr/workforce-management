package com.solvrae.workforcemanagement.common.exception;


public class AccessForbiddenException extends BaseException {
    public AccessForbiddenException(String internalDetail) {
        super(CommonError.FORBIDDEN, internalDetail);
    }
}
