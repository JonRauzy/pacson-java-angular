package com.pacsonmusicschool.backend.common.exception;

import com.pacsonmusicschool.backend.common.exception.builder.ApiException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;

public class NotFoundException extends ApiException {
    public NotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
