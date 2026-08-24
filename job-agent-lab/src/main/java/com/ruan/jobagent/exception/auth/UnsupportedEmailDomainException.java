package com.ruan.jobagent.exception.auth;

public class UnsupportedEmailDomainException extends RuntimeException {

    public UnsupportedEmailDomainException(String message) {
        super(message);
    }
}
