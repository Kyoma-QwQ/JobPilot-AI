package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.favorite.CreateFavoriteQuestionRequest;
import com.ruan.jobagent.dto.favorite.DeleteFavoriteQuestionResponse;
import com.ruan.jobagent.dto.favorite.FavoriteQuestionResponse;
import com.ruan.jobagent.entity.FavoriteQuestion;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionAlreadyExistsException;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionNotFoundException;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionOperationException;
import com.ruan.jobagent.repository.FavoriteQuestionRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
public class FavoriteQuestionService {

    private final FavoriteQuestionRepository favoriteQuestionRepository;

    public FavoriteQuestionService(FavoriteQuestionRepository favoriteQuestionRepository) {
        this.favoriteQuestionRepository = favoriteQuestionRepository;
    }

    @Transactional
    public FavoriteQuestionResponse add(Long userId, CreateFavoriteQuestionRequest request) {
        String question = request.getQuestion().trim();
        String questionHash = hashQuestion(question);
        if (favoriteQuestionRepository.findByUserIdAndQuestionHash(userId, questionHash).isPresent()) {
            throw new FavoriteQuestionAlreadyExistsException("该题已收藏");
        }

        FavoriteQuestion favoriteQuestion = new FavoriteQuestion(
                userId,
                questionHash,
                question,
                normalizeOptional(request.getDifficulty()),
                normalizeOptional(request.getKnowledgePoint()),
                normalizeOptional(request.getJobName())
        );
        try {
            return toResponse(favoriteQuestionRepository.saveAndFlush(favoriteQuestion));
        } catch (DataIntegrityViolationException error) {
            throw new FavoriteQuestionAlreadyExistsException("该题已收藏");
        } catch (DataAccessException error) {
            throw new FavoriteQuestionOperationException("收藏题目失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public List<FavoriteQuestionResponse> getList(Long userId) {
        try {
            return favoriteQuestionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .map(this::toResponse)
                    .toList();
        } catch (DataAccessException error) {
            throw new FavoriteQuestionOperationException("加载收藏失败，请稍后重试", error);
        }
    }

    @Transactional
    public DeleteFavoriteQuestionResponse delete(Long userId, Long id) {
        try {
            long deleted = favoriteQuestionRepository.deleteByIdAndUserId(id, userId);
            if (deleted == 0) {
                throw new FavoriteQuestionNotFoundException("收藏不存在");
            }
            return new DeleteFavoriteQuestionResponse("已取消收藏");
        } catch (FavoriteQuestionNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new FavoriteQuestionOperationException("取消收藏失败，请稍后重试", error);
        }
    }

    private FavoriteQuestionResponse toResponse(FavoriteQuestion favoriteQuestion) {
        return new FavoriteQuestionResponse(
                favoriteQuestion.getId(),
                favoriteQuestion.getQuestion(),
                favoriteQuestion.getDifficulty(),
                favoriteQuestion.getKnowledgePoint(),
                favoriteQuestion.getJobName(),
                favoriteQuestion.getCreatedAt()
        );
    }

    private String hashQuestion(String question) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(question.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("当前环境不支持SHA-256", error);
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
