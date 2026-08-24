package com.ruan.jobagent.exception.wrongquestion;

public class WrongQuestionAlreadyExistsException extends RuntimeException {

    public WrongQuestionAlreadyExistsException(String message) {
        super(message);
    }
}
