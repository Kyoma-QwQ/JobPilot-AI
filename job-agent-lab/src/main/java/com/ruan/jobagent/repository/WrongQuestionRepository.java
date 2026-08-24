package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.WrongQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, Long> {

    Optional<WrongQuestion> findByUserIdAndQuestionHash(Long userId, String questionHash);

    List<WrongQuestion> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("""
            SELECT wrongQuestion FROM WrongQuestion wrongQuestion
            WHERE wrongQuestion.userId = :userId
            ORDER BY CASE WHEN wrongQuestion.lastAnsweredAt IS NULL THEN 1 ELSE 0 END,
                    wrongQuestion.lastAnsweredAt ASC,
                    wrongQuestion.createdAt DESC
            """)
    List<WrongQuestion> findByUserIdOrderByLastAnsweredAtAscNullsLast(
            @Param("userId") Long userId);

    @Query("""
            SELECT wrongQuestion FROM WrongQuestion wrongQuestion
            WHERE wrongQuestion.userId = :userId
            ORDER BY CASE WHEN wrongQuestion.lastAnsweredAt IS NULL THEN 1 ELSE 0 END,
                    wrongQuestion.lastAnsweredAt DESC,
                    wrongQuestion.createdAt DESC
            """)
    List<WrongQuestion> findByUserIdOrderByLastAnsweredAtDescNullsLast(
            @Param("userId") Long userId);

    @Query("""
            SELECT wrongQuestion FROM WrongQuestion wrongQuestion
            WHERE wrongQuestion.userId = :userId
            ORDER BY CASE WHEN wrongQuestion.averageScore IS NULL THEN 1 ELSE 0 END,
                    wrongQuestion.averageScore ASC,
                    wrongQuestion.createdAt DESC
            """)
    List<WrongQuestion> findByUserIdOrderByAverageScoreAscNullsLast(
            @Param("userId") Long userId);

    @Query("""
            SELECT wrongQuestion FROM WrongQuestion wrongQuestion
            WHERE wrongQuestion.userId = :userId
            ORDER BY CASE WHEN wrongQuestion.averageScore IS NULL THEN 1 ELSE 0 END,
                    wrongQuestion.averageScore DESC,
                    wrongQuestion.createdAt DESC
            """)
    List<WrongQuestion> findByUserIdOrderByAverageScoreDescNullsLast(
            @Param("userId") Long userId);

    Optional<WrongQuestion> findByIdAndUserId(Long id, Long userId);

    long deleteByIdAndUserId(Long id, Long userId);
}
