package com.ruan.jobagent.exception.agent;

public class AgentConversationNotFoundException extends RuntimeException {

    public AgentConversationNotFoundException() {
        super("会话不存在");
    }
}
