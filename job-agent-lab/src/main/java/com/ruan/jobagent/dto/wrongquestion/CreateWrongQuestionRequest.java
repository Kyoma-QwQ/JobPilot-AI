package com.ruan.jobagent.dto.wrongquestion;

import jakarta.validation.constraints.NotBlank;

public class CreateWrongQuestionRequest {

    @NotBlank(message = "题目不能为空")
    private String question;

    private String difficulty;
    private String knowledgePoint;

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
}
