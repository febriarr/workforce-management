package com.solvrae.workforcemanagement.common.exception;


public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String internalDetail) {
        super(CommonError.NOT_FOUND, internalDetail);
    }
}
