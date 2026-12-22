package com.pacsonmusicschool.backend.common.exception.builder;

public enum ErrorCode {
    INTERNAL_ERROR,
    STUDENT_NOT_FOUND,
    ACCOUNT_NOT_FOUND,
    EMAIL_NOT_FOUND,
    STUDENT_SELF_ALREADY_EXISTS,
    STUDENT_SELF_MUST_BE_ADULT,
    STUDENT_DEPENDENT_CANNOT_BE_ADULT,
    BAD_CREDENTIAL
}
