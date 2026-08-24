package com.ruan.jobagent.dto.job;

import java.util.List;

public class JobRecommendationResult {

    private List<JobRecommendation> recommendations;

    public List<JobRecommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<JobRecommendation> recommendations) {
        this.recommendations = recommendations;
    }
}
