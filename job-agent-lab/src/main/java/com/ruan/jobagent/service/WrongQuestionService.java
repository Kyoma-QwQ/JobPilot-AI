package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.wrongquestion.CreateWrongQuestionRequest;
import com.ruan.jobagent.dto.wrongquestion.DeleteWrongQuestionResponse;
import com.ruan.jobagent.dto.wrongquestion.WrongQuestionResponse;
import com.ruan.jobagent.entity.WrongQuestion;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionAlreadyExistsException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionNotFoundException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionOperationException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionValidationException;
import com.ruan.jobagent.repository.WrongQuestionRepository;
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
public class WrongQuestionService {

    private final WrongQuestionRepository wrongQuestionRepository;

    public WrongQuestionService(WrongQuestionRepository wrongQuestionRepository) {
        this.wrongQuestionRepository = wrongQuestionRepository;
    }

    @Transactional
    public WrongQuestionResponse add(Long userId, CreateWrongQuestionRequest request) {
        String question = request.getQuestion().trim();
        String questionHash = hashQuestion(question);
        if (wrongQuestionRepository.findByUserIdAndQuestionHash(userId, questionHash).isPresent()) {
            throw new WrongQuestionAlreadyExistsException("该题已在错题集中");
        }

        WrongQuestion wrongQuestion = new WrongQuestion(
                userId,
                questionHash,
                question,
                normalizeOptional(request.getDifficulty()),
                normalizeOptional(request.getKnowledgePoint())
        );
        try {
            return toResponse(wrongQuestionRepository.saveAndFlush(wrongQuestion));
        } catch (DataIntegrityViolationException error) {
            throw new WrongQuestionAlreadyExistsException("该题已在错题集中");
        } catch (DataAccessException error) {
            throw new WrongQuestionOperationException("添加错题失败，请稍后重试", error);
        }
    }

    @Transactional
    public void recordEvaluation(
            Long userId,
            String questionText,
            String difficulty,
            String knowledgePoint,
            int score,
            String referenceAnswer) {
        String question = questionText.trim();
        String questionHash = hashQuestion(question);

        try {
            WrongQuestion wrongQuestion = wrongQuestionRepository
                    .findByUserIdAndQuestionHash(userId, questionHash)
                    .orElse(null);
            if (wrongQuestion == null) {
                if (score >= 60) {
                    return;
                }
                wrongQuestion = new WrongQuestion(
                        userId,
                        questionHash,
                        question,
                        difficulty,
                        knowledgePoint
                );
            }

            wrongQuestion.recordAnswer(score, difficulty, knowledgePoint, referenceAnswer);
            wrongQuestionRepository.save(wrongQuestion);
        } catch (DataAccessException error) {
            throw new WrongQuestionOperationException("更新错题记录失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public List<WrongQuestionResponse> getList(Long userId, String sort) {
        try {
            return findSorted(userId, sort)
                    .stream()
                    .map(this::toResponse)
                    .toList();
        } catch (WrongQuestionValidationException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new WrongQuestionOperationException("加载错题集失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public WrongQuestion getForEvaluation(Long userId, Long id) {
        try {
            return wrongQuestionRepository.findByIdAndUserId(id, userId)
                    .orElseThrow(() -> new WrongQuestionNotFoundException("错题不存在"));
        } catch (WrongQuestionNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new WrongQuestionOperationException("加载错题失败，请稍后重试", error);
        }
    }

    @Transactional
    public DeleteWrongQuestionResponse delete(Long userId, Long id) {
        try {
            long deleted = wrongQuestionRepository.deleteByIdAndUserId(id, userId);
            if (deleted == 0) {
                throw new WrongQuestionNotFoundException("错题不存在");
            }
            return new DeleteWrongQuestionResponse("错题已移除");
        } catch (WrongQuestionNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new WrongQuestionOperationException("移除错题失败，请稍后重试", error);
        }
    }

    private WrongQuestionResponse toResponse(WrongQuestion wrongQuestion) {
        return new WrongQuestionResponse(
                wrongQuestion.getId(),
                wrongQuestion.getQuestion(),
                wrongQuestion.getDifficulty(),
                wrongQuestion.getKnowledgePoint(),
                wrongQuestion.getLastScore(),
                wrongQuestion.getAverageScore(),
                wrongQuestion.getAnswerCount(),
                wrongQuestion.getLastAnsweredAt(),
                wrongQuestion.getCreatedAt()
        );
    }

    private List<WrongQuestion> findSorted(Long userId, String sort) {
        return switch (sort) {
            case "createdAtDesc" -> wrongQuestionRepository
                    .findByUserIdOrderByCreatedAtDesc(userId);
            case "lastAnsweredAtAsc" -> wrongQuestionRepository
                    .findByUserIdOrderByLastAnsweredAtAscNullsLast(userId);
            case "lastAnsweredAtDesc" -> wrongQuestionRepository
                    .findByUserIdOrderByLastAnsweredAtDescNullsLast(userId);
            case "averageScoreAsc" -> wrongQuestionRepository
                    .findByUserIdOrderByAverageScoreAscNullsLast(userId);
            case "averageScoreDesc" -> wrongQuestionRepository
                    .findByUserIdOrderByAverageScoreDescNullsLast(userId);
            default -> throw new WrongQuestionValidationException("不支持的错题排序方式");
        };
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
