package com.pacsonmusicschool.backend.common.exception.builder;

public enum ErrorCode {
    INTERNAL_ERROR,
    STUDENT_NOT_FOUND,
    ACCOUNT_NOT_FOUND,
    EMAIL_NOT_FOUND,
    STUDENT_ALREADY_EXISTS,
    STUDENT_MUST_BE_ADULT,
    STUDENT_ADULT_NAME_FROM_ACCOUNT,
    BAD_CREDENTIAL
}
