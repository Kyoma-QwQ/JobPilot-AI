package com.ruan.jobagent.service;

import com.ruan.jobagent.entity.AgentConversation;
import com.ruan.jobagent.exception.agent.AgentConversationNotFoundException;
import com.ruan.jobagent.repository.AgentConversationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AgentConversationService {

    private final AgentConversationRepository conversationRepository;

    public AgentConversationService(AgentConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    @Transactional
    public String create(Long userId) {
        String conversationId = UUID.randomUUID().toString();
        conversationRepository.save(new AgentConversation(conversationId, userId));
        return conversationId;
    }

    @Transactional
    public String requireOwnedAndTouch(String conversationId, Long userId) {
        String normalizedId = normalizeConversationId(conversationId);
        AgentConversation conversation = conversationRepository
                .findByConversationIdAndUserId(normalizedId, userId)
                .orElseThrow(AgentConversationNotFoundException::new);
        conversation.touch();
        return normalizedId;
    }

    @Transactional
    public void removeFailedConversation(String conversationId, Long userId) {
        conversationRepository.deleteByConversationIdAndUserId(conversationId, userId);
    }

    private String normalizeConversationId(String conversationId) {
        try {
            return UUID.fromString(conversationId.trim()).toString();
        } catch (RuntimeException error) {
            throw new AgentConversationNotFoundException();
        }
    }
}
