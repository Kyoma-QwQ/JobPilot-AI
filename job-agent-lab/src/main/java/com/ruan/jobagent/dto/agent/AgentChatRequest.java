package com.ruan.jobagent.dto.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgentChatRequest(
        @NotBlank(message = "会话标识不能为空")
        @Size(max = 36, message = "会话标识格式不正确")
        String conversationId,

        @NotBlank(message = "追问内容不能为空")
        @Size(max = 2000, message = "追问内容不能超过2000位")
        String message) {
}
