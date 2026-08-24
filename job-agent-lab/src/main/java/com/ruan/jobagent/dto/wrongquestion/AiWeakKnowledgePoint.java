package com.ruan.jobagent.dto.wrongquestion;

import java.util.List;

public class AiWeakKnowledgePoint {

    private String knowledgePoint;
    private String reason;
    private List<String> reviewSuggestions;

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public void setKnowledgePoint(String knowledgePoint) {
        this.knowledgePoint = knowledgePoint;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<String> getReviewSuggestions() {
        return reviewSuggestions;
    }

    public void setReviewSuggestions(List<String> reviewSuggestions) {
        this.reviewSuggestions = reviewSuggestions;
    }
}
