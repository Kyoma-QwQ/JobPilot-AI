package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.history.DeleteHistoryResponse;
import com.ruan.jobagent.dto.history.HistoryDetailResponse;
import com.ruan.jobagent.dto.history.HistorySummaryResponse;
import com.ruan.jobagent.dto.interview.AnswerEvaluationResult;
import com.ruan.jobagent.entity.AnswerHistoryRecord;
import com.ruan.jobagent.exception.history.HistoryNotFoundException;
import com.ruan.jobagent.exception.history.HistoryOperationException;
import com.ruan.jobagent.repository.AnswerHistoryRecordRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class HistoryService {

    private static final int MAXIMUM_HISTORY_COUNT = 10;

    private final AnswerHistoryRecordRepository historyRepository;
    private final ObjectMapper objectMapper;

    public HistoryService(
            AnswerHistoryRecordRepository historyRepository,
            ObjectMapper objectMapper) {
        this.historyRepository = historyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void recordAnswer(
            Long userId,
            String jobName,
            String question,
            String difficulty,
            String knowledgePoint,
            String userAnswer,
            AnswerEvaluationResult evaluation) {
        AnswerHistoryRecord record = new AnswerHistoryRecord();
        record.setUserId(userId);
        record.setJobName(normalizeOptional(jobName));
        record.setQuestion(question.trim());
        record.setDifficulty(normalizeOptional(difficulty));
        record.setKnowledgePoint(normalizeOptional(knowledgePoint));
        record.setUserAnswer(userAnswer);
        record.setScore(evaluation.getScore());
        record.setLevel(evaluation.getLevel());
        record.setComment(evaluation.getComment());
        record.setSuggestionsJson(writeSuggestions(evaluation.getSuggestions()));
        record.setReferenceAnswer(evaluation.getReferenceAnswer());

        try {
            historyRepository.saveAndFlush(record);
            List<AnswerHistoryRecord> records = historyRepository
                    .findByUserIdOrderByAnsweredAtDescIdDesc(userId);
            if (records.size() > MAXIMUM_HISTORY_COUNT) {
                historyRepository.deleteAllInBatch(
                        records.subList(MAXIMUM_HISTORY_COUNT, records.size())
                );
            }
        } catch (DataAccessException error) {
            throw new HistoryOperationException("保存作答历史失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public List<HistorySummaryResponse> getList(Long userId) {
        try {
            return historyRepository.findTop10ByUserIdOrderByAnsweredAtDescIdDesc(userId)
                    .stream()
                    .map(this::toSummary)
                    .toList();
        } catch (DataAccessException error) {
            throw new HistoryOperationException("加载历史记录失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public HistoryDetailResponse getDetail(Long userId, Long id) {
        try {
            AnswerHistoryRecord record = historyRepository.findByIdAndUserId(id, userId)
                    .orElseThrow(() -> new HistoryNotFoundException("记录不存在"));
            return toDetail(record);
        } catch (HistoryNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new HistoryOperationException("加载历史记录失败，请稍后重试", error);
        }
    }

    @Transactional
    public DeleteHistoryResponse delete(Long userId, Long id) {
        try {
            long deleted = historyRepository.deleteByIdAndUserId(id, userId);
            if (deleted == 0) {
                throw new HistoryNotFoundException("记录不存在");
            }
            return new DeleteHistoryResponse("记录已删除");
        } catch (HistoryNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new HistoryOperationException("删除记录失败，请稍后重试", error);
        }
    }

    private HistorySummaryResponse toSummary(AnswerHistoryRecord record) {
        HistorySummaryResponse response = new HistorySummaryResponse();
        response.setId(record.getId());
        response.setJobName(record.getJobName());
        response.setQuestion(record.getQuestion());
        response.setDifficulty(record.getDifficulty());
        response.setKnowledgePoint(record.getKnowledgePoint());
        response.setScore(record.getScore());
        response.setLevel(record.getLevel());
        response.setAnsweredAt(record.getAnsweredAt());
        return response;
    }

    private HistoryDetailResponse toDetail(AnswerHistoryRecord record) {
        HistoryDetailResponse response = new HistoryDetailResponse();
        response.setId(record.getId());
        response.setJobName(record.getJobName());
        response.setQuestion(record.getQuestion());
        response.setDifficulty(record.getDifficulty());
        response.setKnowledgePoint(record.getKnowledgePoint());
        response.setUserAnswer(record.getUserAnswer());
        response.setScore(record.getScore());
        response.setLevel(record.getLevel());
        response.setComment(record.getComment());
        response.setSuggestions(readSuggestions(record.getSuggestionsJson()));
        response.setReferenceAnswer(record.getReferenceAnswer());
        response.setAnsweredAt(record.getAnsweredAt());
        return response;
    }

    private String writeSuggestions(List<String> suggestions) {
        try {
            return objectMapper.writeValueAsString(suggestions == null ? List.of() : suggestions);
        } catch (JacksonException error) {
            throw new HistoryOperationException("保存作答历史失败，请稍后重试", error);
        }
    }

    private List<String> readSuggestions(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        try {
            String[] suggestions = objectMapper.readValue(value, String[].class);
            if (suggestions == null) {
                return List.of();
            }
            return Arrays.stream(suggestions)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (JacksonException error) {
            throw new HistoryOperationException("历史记录内容无法读取", error);
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
