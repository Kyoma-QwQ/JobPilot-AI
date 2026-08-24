package com.ruan.jobagent.dto.wrongquestion;

import com.ruan.jobagent.dto.interview.InterviewQuestion;

import java.util.List;

public class WrongBookAnalysisResult {

    private String summary;
    private List<KnowledgePointStat> statistics;
    private List<AiWeakKnowledgePoint> weakKnowledgePoints;
    private List<InterviewQuestion> reinforcementQuestions;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<KnowledgePointStat> getStatistics() {
        return statistics;
    }

    public void setStatistics(List<KnowledgePointStat> statistics) {
        this.statistics = statistics;
    }

    public List<AiWeakKnowledgePoint> getWeakKnowledgePoints() {
        return weakKnowledgePoints;
    }

    public void setWeakKnowledgePoints(List<AiWeakKnowledgePoint> weakKnowledgePoints) {
        this.weakKnowledgePoints = weakKnowledgePoints;
    }

    public List<InterviewQuestion> getReinforcementQuestions() {
        return reinforcementQuestions;
    }

    public void setReinforcementQuestions(List<InterviewQuestion> reinforcementQuestions) {
        this.reinforcementQuestions = reinforcementQuestions;
    }
}
