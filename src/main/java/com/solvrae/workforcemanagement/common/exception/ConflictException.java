package com.solvrae.workforcemanagement.common.exception;


public class ConflictException extends BaseException {
    public ConflictException(String internalDetail) {
        super(CommonError.CONFLICT, internalDetail);
    }
}
