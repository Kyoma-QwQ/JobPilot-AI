package com.ruan.jobagent.repository;

import com.ruan.jobagent.entity.QuestionBankFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionBankFolderRepository extends JpaRepository<QuestionBankFolder, Long> {

    Optional<QuestionBankFolder> findByIdAndUserId(Long id, Long userId);

    List<QuestionBankFolder> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);

    boolean existsByUserIdAndParentIdAndName(Long userId, Long parentId, String name);

    boolean existsByUserIdAndParentIdAndNameAndIdNot(Long userId, Long parentId, String name, Long id);
}
