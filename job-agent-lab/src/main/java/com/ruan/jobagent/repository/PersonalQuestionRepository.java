package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.PersonalQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonalQuestionRepository extends JpaRepository<PersonalQuestion, Long> {

    boolean existsByUserIdAndFolderIdAndQuestionHash(Long userId, Long folderId, String questionHash);

    List<PersonalQuestion> findByUserIdAndFolderIdOrderByCreatedAtDesc(Long userId, Long folderId);

    long deleteByIdAndUserId(Long id, Long userId);
}
