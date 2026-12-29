package com.solvrae.workforcemanagement.identity.internal;

import com.solvrae.workforcemanagement.common.exception.BaseException;

public class IdentityException extends BaseException {
    public IdentityException(IdentityError error, String internalDetail) {
        super(error, internalDetail);
    }
}
