package com.pacsonmusicschool.backend.common.exception;

import com.pacsonmusicschool.backend.common.exception.builder.ApiException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;

public class BadCredentialsException extends ApiException {
    public BadCredentialsException() {
        super(ErrorCode.BAD_CREDENTIAL, "Email or password is incorrect");
    }
}
