package com.ruan.jobagent.exception.auth;

public class VerificationCodeRateLimitException extends RuntimeException {

    public VerificationCodeRateLimitException(String message) {
        super(message);
    }
}
