package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.AnswerHistoryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnswerHistoryRecordRepository extends JpaRepository<AnswerHistoryRecord, Long> {

    List<AnswerHistoryRecord> findTop10ByUserIdOrderByAnsweredAtDescIdDesc(Long userId);

    List<AnswerHistoryRecord> findByUserIdOrderByAnsweredAtDescIdDesc(Long userId);

    Optional<AnswerHistoryRecord> findByIdAndUserId(Long id, Long userId);

    long deleteByIdAndUserId(Long id, Long userId);
}
