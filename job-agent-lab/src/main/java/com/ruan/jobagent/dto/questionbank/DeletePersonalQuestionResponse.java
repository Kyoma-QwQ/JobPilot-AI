package com.ruan.jobagent.dto.questionbank;

public class DeletePersonalQuestionResponse {

    private String message;

    public DeletePersonalQuestionResponse() {
    }

    public DeletePersonalQuestionResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
