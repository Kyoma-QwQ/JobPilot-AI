package com.ruan.jobagent.dto.job;

import jakarta.validation.constraints.NotBlank;

public class TechStackRecommendRequest {

    @NotBlank(message = "技术栈不能为空")
    private String techStack;

    public String getTechStack() {
        return techStack;
    }

    public void setTechStack(String techStack) {
        this.techStack = techStack;
    }
}
