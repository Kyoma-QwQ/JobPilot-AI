package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.AgentConversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AgentConversationRepository extends JpaRepository<AgentConversation, String> {

    Optional<AgentConversation> findByConversationIdAndUserId(String conversationId, Long userId);

    long deleteByConversationIdAndUserId(String conversationId, Long userId);
}
