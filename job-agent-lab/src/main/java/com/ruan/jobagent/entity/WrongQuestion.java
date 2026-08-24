package com.ruan.jobagent.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "wrong_questions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wrong_questions_user_question_hash",
                columnNames = {"user_id", "question_hash"}
        ),
        indexes = @Index(name = "idx_wrong_questions_user_id", columnList = "user_id")
)
public class WrongQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "question_hash", nullable = false, length = 64)
    private String questionHash;

    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "difficulty", length = 20)
    private String difficulty;

    @Column(name = "knowledge_point", length = 200)
    private String knowledgePoint;

    @Column(name = "reference_answer", columnDefinition = "TEXT")
    private String referenceAnswer;

    @Column(name = "last_score")
    private Integer lastScore;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore = 0;

    @Column(name = "answer_count", nullable = false)
    private Integer answerCount = 0;

    @Column(name = "average_score")
    private Double averageScore;

    @Column(name = "last_answered_at")
    private LocalDateTime lastAnsweredAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected WrongQuestion() {
    }

    public WrongQuestion(
            Long userId,
            String questionHash,
            String question,
            String difficulty,
            String knowledgePoint) {
        this.userId = userId;
        this.questionHash = questionHash;
        this.question = question;
        this.difficulty = difficulty;
        this.knowledgePoint = knowledgePoint;
    }

    @PrePersist
    void setCreatedAt() {
        LocalDateTime now = LocalDateTime.now();
        if (totalScore == null) {
            totalScore = 0;
        }
        if (answerCount == null) {
            answerCount = 0;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void setUpdatedAt() {
        updatedAt = LocalDateTime.now();
    }

    public void recordAnswer(
            int score,
            String difficulty,
            String knowledgePoint,
            String referenceAnswer) {
        this.difficulty = difficulty;
        this.knowledgePoint = knowledgePoint;
        if (referenceAnswer != null && !referenceAnswer.isBlank()) {
            this.referenceAnswer = referenceAnswer;
        }
        lastScore = score;
        totalScore += score;
        answerCount += 1;
        averageScore = totalScore.doubleValue() / answerCount;
        lastAnsweredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getQuestionHash() {
        return questionHash;
    }

    public String getQuestion() {
        return question;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public String getReferenceAnswer() {
        return referenceAnswer;
    }

    public Integer getLastScore() {
        return lastScore;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public Integer getAnswerCount() {
        return answerCount;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public LocalDateTime getLastAnsweredAt() {
        return lastAnsweredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
