package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.JobHistoryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobHistoryRecordRepository extends JpaRepository<JobHistoryRecord, Long> {

    List<JobHistoryRecord> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<JobHistoryRecord> findByIdAndUserId(Long id, Long userId);

    long deleteByIdAndUserId(Long id, Long userId);
}
