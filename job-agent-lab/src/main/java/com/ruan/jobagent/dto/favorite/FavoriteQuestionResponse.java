package com.ruan.jobagent.dto.favorite;

import java.time.LocalDateTime;

public record FavoriteQuestionResponse(
        Long id,
        String question,
        String difficulty,
        String knowledgePoint,
        String jobName,
        LocalDateTime createdAt) {
}
