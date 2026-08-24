package com.ruan.jobagent.service;

import com.ruan.jobagent.dto.questionbank.CreatePersonalQuestionRequest;
import com.ruan.jobagent.dto.questionbank.CreateQuestionBankFolderRequest;
import com.ruan.jobagent.dto.questionbank.DeletePersonalQuestionResponse;
import com.ruan.jobagent.dto.questionbank.PersonalQuestionResponse;
import com.ruan.jobagent.dto.questionbank.QuestionBankFolderResponse;
import com.ruan.jobagent.dto.questionbank.RenameQuestionBankFolderRequest;
import com.ruan.jobagent.entity.PersonalQuestion;
import com.ruan.jobagent.entity.QuestionBankFolder;
import com.ruan.jobagent.exception.questionbank.QuestionBankConflictException;
import com.ruan.jobagent.exception.questionbank.QuestionBankNotFoundException;
import com.ruan.jobagent.exception.questionbank.QuestionBankOperationException;
import com.ruan.jobagent.exception.questionbank.QuestionBankValidationException;
import com.ruan.jobagent.repository.PersonalQuestionRepository;
import com.ruan.jobagent.repository.QuestionBankFolderRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class QuestionBankService {

    private static final Set<String> ALLOWED_DIFFICULTIES = Set.of("基础", "中等", "困难");

    private final QuestionBankFolderRepository folderRepository;
    private final PersonalQuestionRepository questionRepository;

    public QuestionBankService(
            QuestionBankFolderRepository folderRepository,
            PersonalQuestionRepository questionRepository) {
        this.folderRepository = folderRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public QuestionBankFolderResponse createFolder(
            Long userId,
            CreateQuestionBankFolderRequest request) {
        String name = normalizeRequired(request.getName(), "目录名称不能为空");
        Long parentId = request.getParentId();

        try {
            if (parentId != null) {
                folderRepository.findByIdAndUserId(parentId, userId)
                        .orElseThrow(() -> new QuestionBankValidationException("父目录不存在或不可用"));
            }

            if (folderRepository.existsByUserIdAndParentIdAndName(userId, parentId, name)) {
                throw new QuestionBankConflictException("同一目录下已存在同名目录");
            }

            QuestionBankFolder folder = new QuestionBankFolder();
            folder.setUserId(userId);
            folder.setName(name);
            folder.setParentId(parentId);
            return toFolderResponse(folderRepository.saveAndFlush(folder));
        } catch (DataIntegrityViolationException error) {
            throw new QuestionBankConflictException("同一目录下已存在同名目录");
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("创建目录失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public List<QuestionBankFolderResponse> getFolderTree(Long userId) {
        try {
            List<QuestionBankFolder> folders = folderRepository
                    .findByUserIdOrderByCreatedAtAscIdAsc(userId);
            Map<Long, List<QuestionBankFolder>> childrenByParentId = new HashMap<>();
            for (QuestionBankFolder folder : folders) {
                childrenByParentId.computeIfAbsent(
                        folder.getParentId(),
                        ignored -> new ArrayList<>()
                ).add(folder);
            }

            List<QuestionBankFolderResponse> roots = new ArrayList<>();
            Set<Long> addedFolderIds = new HashSet<>();
            for (QuestionBankFolder root : childrenByParentId.getOrDefault(null, List.of())) {
                QuestionBankFolderResponse response = buildFolderTree(
                        root,
                        childrenByParentId,
                        new HashSet<>(),
                        addedFolderIds
                );
                if (response != null) {
                    roots.add(response);
                }
            }

            for (QuestionBankFolder folder : folders) {
                if (addedFolderIds.contains(folder.getId())) {
                    continue;
                }
                QuestionBankFolderResponse response = buildFolderTree(
                        folder,
                        childrenByParentId,
                        new HashSet<>(),
                        addedFolderIds
                );
                if (response != null) {
                    roots.add(response);
                }
            }
            return roots;
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("加载目录失败，请稍后重试", error);
        }
    }

    @Transactional
    public QuestionBankFolderResponse renameFolder(
            Long userId,
            Long folderId,
            RenameQuestionBankFolderRequest request) {
        String name = normalizeRequired(request.getName(), "目录名称不能为空");

        try {
            QuestionBankFolder folder = folderRepository.findByIdAndUserId(folderId, userId)
                    .orElseThrow(() -> new QuestionBankNotFoundException("目录不存在"));
            if (folderRepository.existsByUserIdAndParentIdAndNameAndIdNot(
                    userId, folder.getParentId(), name, folderId)) {
                throw new QuestionBankConflictException("同一目录下已存在同名目录");
            }

            folder.setName(name);
            return toFolderResponse(folderRepository.saveAndFlush(folder));
        } catch (DataIntegrityViolationException error) {
            throw new QuestionBankConflictException("同一目录下已存在同名目录");
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("修改目录失败，请稍后重试", error);
        }
    }

    @Transactional
    public PersonalQuestionResponse addQuestion(
            Long userId,
            CreatePersonalQuestionRequest request) {
        String question = normalizeRequired(request.getQuestion(), "题目不能为空");
        String difficulty = normalizeRequired(request.getDifficulty(), "难度不能为空");
        if (!ALLOWED_DIFFICULTIES.contains(difficulty)) {
            throw new QuestionBankValidationException("难度只能是基础、中等或困难");
        }

        try {
            QuestionBankFolder folder = folderRepository.findByIdAndUserId(request.getFolderId(), userId)
                    .orElseThrow(() -> new QuestionBankNotFoundException("目录不存在"));

            String questionHash = hashQuestion(question);
            if (questionRepository.existsByUserIdAndFolderIdAndQuestionHash(
                    userId, folder.getId(), questionHash)) {
                throw new QuestionBankConflictException("该目录中已存在相同题目");
            }

            PersonalQuestion personalQuestion = new PersonalQuestion();
            personalQuestion.setUserId(userId);
            personalQuestion.setFolderId(folder.getId());
            personalQuestion.setQuestion(question);
            personalQuestion.setQuestionHash(questionHash);
            personalQuestion.setDifficulty(difficulty);
            personalQuestion.setKnowledgePoint(normalizeOptional(request.getKnowledgePoint()));
            return toQuestionResponse(questionRepository.saveAndFlush(personalQuestion));
        } catch (DataIntegrityViolationException error) {
            throw new QuestionBankConflictException("该目录中已存在相同题目");
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("添加题目失败，请稍后重试", error);
        }
    }

    @Transactional(readOnly = true)
    public List<PersonalQuestionResponse> getQuestions(Long userId, Long folderId) {
        try {
            folderRepository.findByIdAndUserId(folderId, userId)
                    .orElseThrow(() -> new QuestionBankNotFoundException("目录不存在"));

            return questionRepository.findByUserIdAndFolderIdOrderByCreatedAtDesc(userId, folderId)
                    .stream()
                    .map(this::toQuestionResponse)
                    .toList();
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("加载题目失败，请稍后重试", error);
        }
    }

    @Transactional
    public DeletePersonalQuestionResponse deleteQuestion(Long userId, Long questionId) {
        try {
            long deleted = questionRepository.deleteByIdAndUserId(questionId, userId);
            if (deleted == 0) {
                throw new QuestionBankNotFoundException("题目不存在");
            }
            return new DeletePersonalQuestionResponse("题目已移除");
        } catch (QuestionBankNotFoundException error) {
            throw error;
        } catch (DataAccessException error) {
            throw new QuestionBankOperationException("移除题目失败，请稍后重试", error);
        }
    }

    private QuestionBankFolderResponse toFolderResponse(QuestionBankFolder folder) {
        QuestionBankFolderResponse response = new QuestionBankFolderResponse();
        response.setId(folder.getId());
        response.setName(folder.getName());
        response.setParentId(folder.getParentId());
        response.setCreatedAt(folder.getCreatedAt());
        response.setUpdatedAt(folder.getUpdatedAt());
        response.setChildren(new ArrayList<>());
        return response;
    }

    private QuestionBankFolderResponse buildFolderTree(
            QuestionBankFolder folder,
            Map<Long, List<QuestionBankFolder>> childrenByParentId,
            Set<Long> currentPath,
            Set<Long> addedFolderIds) {
        Long folderId = folder.getId();
        if (folderId == null
                || currentPath.contains(folderId)
                || addedFolderIds.contains(folderId)) {
            return null;
        }

        currentPath.add(folderId);
        addedFolderIds.add(folderId);
        QuestionBankFolderResponse response = toFolderResponse(folder);
        for (QuestionBankFolder child : childrenByParentId.getOrDefault(folderId, List.of())) {
            QuestionBankFolderResponse childResponse = buildFolderTree(
                    child,
                    childrenByParentId,
                    currentPath,
                    addedFolderIds
            );
            if (childResponse != null) {
                response.getChildren().add(childResponse);
            }
        }
        currentPath.remove(folderId);
        return response;
    }

    private PersonalQuestionResponse toQuestionResponse(PersonalQuestion question) {
        PersonalQuestionResponse response = new PersonalQuestionResponse();
        response.setId(question.getId());
        response.setFolderId(question.getFolderId());
        response.setQuestion(question.getQuestion());
        response.setDifficulty(question.getDifficulty());
        response.setKnowledgePoint(question.getKnowledgePoint());
        response.setCreatedAt(question.getCreatedAt());
        response.setUpdatedAt(question.getUpdatedAt());
        return response;
    }

    private String hashQuestion(String question) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(question.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("当前环境不支持SHA-256", error);
        }
    }

    private String normalizeRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new QuestionBankValidationException(message);
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
