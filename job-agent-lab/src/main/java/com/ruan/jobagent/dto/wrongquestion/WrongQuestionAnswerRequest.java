package com.ruan.jobagent.dto.wrongquestion;

import jakarta.validation.constraints.NotBlank;

public class WrongQuestionAnswerRequest {

    @NotBlank(message = "用户答案不能为空")
    private String userAnswer;

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }
}
