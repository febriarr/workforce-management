package com.solvrae.workforcemanagement.common.exception;


public class InvalidRequestException extends BaseException {
    public InvalidRequestException(String internalDetail) {
        super(CommonError.BAD_REQUEST, internalDetail);
    }
}
