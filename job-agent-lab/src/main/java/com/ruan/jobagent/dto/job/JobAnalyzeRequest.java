package com.ruan.jobagent.dto.job;
import jakarta.validation.constraints.NotBlank;
public class JobAnalyzeRequest
{
    @NotBlank(message = "岗位描述不能为空")
    private String jobDescription;

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
}
