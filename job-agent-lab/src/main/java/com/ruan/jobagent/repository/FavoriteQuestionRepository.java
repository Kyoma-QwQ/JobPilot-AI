package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.FavoriteQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteQuestionRepository extends JpaRepository<FavoriteQuestion, Long> {

    Optional<FavoriteQuestion> findByUserIdAndQuestionHash(Long userId, String questionHash);

    List<FavoriteQuestion> findByUserIdOrderByCreatedAtDesc(Long userId);

    long deleteByIdAndUserId(Long id, Long userId);
}
