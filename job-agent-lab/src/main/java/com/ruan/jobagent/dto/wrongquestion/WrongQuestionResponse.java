package com.ruan.jobagent.dto.wrongquestion;

import java.time.LocalDateTime;

public record WrongQuestionResponse(
        Long id,
        String question,
        String difficulty,
        String knowledgePoint,
        Integer lastScore,
        Double averageScore,
        Integer answerCount,
        LocalDateTime lastAnsweredAt,
        LocalDateTime createdAt) {
}
