package com.pacsonmusicschool.backend.common.exception;

import com.pacsonmusicschool.backend.common.exception.builder.ApiException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;

public class BadTokenException extends ApiException {
    public BadTokenException() {
        super(ErrorCode.BAD_TOKEN, "This token has expired");
    }
}
