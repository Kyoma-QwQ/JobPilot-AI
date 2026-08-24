package com.ruan.jobagent.dto.interview;

import jakarta.validation.constraints.NotBlank;

public class AnswerEvaluationRequest {

    @NotBlank(message = "面试题不能为空")
    private String question;

    @NotBlank(message = "题目难度不能为空")
    private String difficulty;

    @NotBlank(message = "知识点不能为空")
    private String knowledgePoint;

    @NotBlank(message = "用户答案不能为空")
    private String userAnswer;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public void setKnowledgePoint(String knowledgePoint) {
        this.knowledgePoint = knowledgePoint;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }
}
