package com.ruan.jobagent.dto.job;

import com.ruan.jobagent.dto.interview.InterviewQuestion;

import java.util.List;

public class JobDetailResult {

    private String jobName;
    private List<String> requirements;
    private List<String> suggestions;
    private List<InterviewQuestion> interviewQuestions;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public List<String> getRequirements() {
        return requirements;
    }

    public void setRequirements(List<String> requirements) {
        this.requirements = requirements;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    public List<InterviewQuestion> getInterviewQuestions() {
        return interviewQuestions;
    }

    public void setInterviewQuestions(List<InterviewQuestion> interviewQuestions) {
        this.interviewQuestions = interviewQuestions;
    }
}
