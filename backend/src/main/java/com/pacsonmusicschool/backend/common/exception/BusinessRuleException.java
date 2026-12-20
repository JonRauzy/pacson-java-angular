package com.pacsonmusicschool.backend.common.exception;

// 422 error for business rule violations, e.g. "Self relationship must have age group ADULT"
public class BusinessRuleException extends ApiException {
    public BusinessRuleException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

}
