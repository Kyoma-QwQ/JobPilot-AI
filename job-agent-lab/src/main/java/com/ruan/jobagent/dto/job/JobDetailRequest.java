package com.ruan.jobagent.dto.job;

import jakarta.validation.constraints.NotBlank;

public class JobDetailRequest {

    @NotBlank(message = "岗位名称不能为空")
    private String jobName;

    @NotBlank(message = "技术栈不能为空")
    private String techStack;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getTechStack() {
        return techStack;
    }

    public void setTechStack(String techStack) {
        this.techStack = techStack;
    }
}
