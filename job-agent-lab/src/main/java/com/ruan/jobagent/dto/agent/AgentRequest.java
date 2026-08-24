package com.ruan.jobagent.dto.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AgentRequest {

    @NotBlank(message = "岗位描述不能为空")
    private String jobDescription;

    @Size(max = 200, message = "分析目标不能超过200位")
    private String goal;

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }
}
