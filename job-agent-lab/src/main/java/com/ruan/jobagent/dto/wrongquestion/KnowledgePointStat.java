package com.ruan.jobagent.dto.wrongquestion;

import java.util.List;

public class KnowledgePointStat {

    private String knowledgePoint;
    private int questionCount;
    private int answerCount;
    private Double averageScore;
    private List<Integer> lastScores;

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public void setKnowledgePoint(String knowledgePoint) {
        this.knowledgePoint = knowledgePoint;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public int getAnswerCount() {
        return answerCount;
    }

    public void setAnswerCount(int answerCount) {
        this.answerCount = answerCount;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public List<Integer> getLastScores() {
        return lastScores;
    }

    public void setLastScores(List<Integer> lastScores) {
        this.lastScores = lastScores;
    }
}
