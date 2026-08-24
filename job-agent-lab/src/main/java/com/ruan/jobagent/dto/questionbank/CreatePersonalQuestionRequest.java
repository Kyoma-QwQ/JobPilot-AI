package com.ruan.jobagent.dto.questionbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreatePersonalQuestionRequest {

    @NotNull(message = "目录不能为空")
    private Long folderId;

    @NotBlank(message = "题目不能为空")
    @Size(max = 10000, message = "题目不能超过10000位")
    private String question;

    @NotBlank(message = "难度不能为空")
    @Pattern(regexp = "基础|中等|困难", message = "难度只能是基础、中等或困难")
    private String difficulty;

    @Size(max = 200, message = "知识点不能超过200位")
    private String knowledgePoint;

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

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
