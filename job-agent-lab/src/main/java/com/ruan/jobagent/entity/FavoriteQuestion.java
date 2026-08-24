package com.ruan.jobagent.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "favorite_questions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_favorite_questions_user_question_hash",
                columnNames = {"user_id", "question_hash"}
        ),
        indexes = @Index(name = "idx_favorite_questions_user_id", columnList = "user_id")
)
public class FavoriteQuestion {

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

    @Column(name = "job_name", length = 100)
    private String jobName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected FavoriteQuestion() {
    }

    public FavoriteQuestion(
            Long userId,
            String questionHash,
            String question,
            String difficulty,
            String knowledgePoint,
            String jobName) {
        this.userId = userId;
        this.questionHash = questionHash;
        this.question = question;
        this.difficulty = difficulty;
        this.knowledgePoint = knowledgePoint;
        this.jobName = jobName;
    }

    @PrePersist
    void setCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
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

    public String getJobName() {
        return jobName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
