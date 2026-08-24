package com.ruan.jobagent.dto.history;

public class DeleteHistoryResponse {

    private String message;

    public DeleteHistoryResponse() {
    }

    public DeleteHistoryResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
