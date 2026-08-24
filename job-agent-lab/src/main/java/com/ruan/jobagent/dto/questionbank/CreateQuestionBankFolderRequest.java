package com.ruan.jobagent.dto.questionbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateQuestionBankFolderRequest {

    @NotBlank(message = "目录名称不能为空")
    @Size(max = 100, message = "目录名称不能超过100位")
    private String name;

    private Long parentId;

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
}
