package com.ruan.jobagent.dto.questionbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class QuestionTextImportRequest {

    @NotBlank(message = "请输入需要识别的题目文字")
    @Size(max = 20000, message = "题目文字不能超过20000字符")
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
