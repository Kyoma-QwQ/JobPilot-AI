package com.ruan.jobagent.exception.history;

public class HistoryValidationException extends RuntimeException {

    public HistoryValidationException(String message) {
        super(message);
    }

    public HistoryValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
