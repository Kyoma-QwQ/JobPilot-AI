package com.ruan.jobagent.dto.history;

import com.ruan.jobagent.dto.agent.AgentResult;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;

public record CreateHistoryRequest(
        @NotBlank(message = "记录标题不能为空")
        @Size(max = 100, message = "记录标题不能超过100位")
        String title,

        @NotBlank(message = "岗位描述不能为空")
        @Size(max = 10000, message = "岗位描述不能超过10000位")
        String jobDescription,

        @NotNull(message = "分析类型不能为空")
        JsonNode analysisType,

        @NotNull(message = "分析结果不能为空")
        AgentResult result) {
}
