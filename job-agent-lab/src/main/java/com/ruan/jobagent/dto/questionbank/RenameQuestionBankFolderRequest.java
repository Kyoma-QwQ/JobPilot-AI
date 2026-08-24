package com.ruan.jobagent.dto.questionbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RenameQuestionBankFolderRequest {

    @NotBlank(message = "目录名称不能为空")
    @Size(max = 100, message = "目录名称不能超过100位")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
