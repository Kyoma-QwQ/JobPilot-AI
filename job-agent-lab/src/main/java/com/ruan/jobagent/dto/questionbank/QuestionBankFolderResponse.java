package com.ruan.jobagent.dto.questionbank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class QuestionBankFolderResponse {

    private Long id;
    private String name;
    private Long parentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<QuestionBankFolderResponse> children = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<QuestionBankFolderResponse> getChildren() {
        return children;
    }

    public void setChildren(List<QuestionBankFolderResponse> children) {
        this.children = children == null ? new ArrayList<>() : children;
    }
}
