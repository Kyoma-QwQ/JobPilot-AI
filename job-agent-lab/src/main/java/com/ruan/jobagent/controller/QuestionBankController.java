package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.questionbank.CreatePersonalQuestionRequest;
import com.ruan.jobagent.dto.questionbank.CreateQuestionBankFolderRequest;
import com.ruan.jobagent.dto.questionbank.DeletePersonalQuestionResponse;
import com.ruan.jobagent.dto.questionbank.PersonalQuestionResponse;
import com.ruan.jobagent.dto.questionbank.QuestionBankFolderResponse;
import com.ruan.jobagent.dto.questionbank.QuestionTextImportRequest;
import com.ruan.jobagent.dto.questionbank.QuestionTextImportResult;
import com.ruan.jobagent.dto.questionbank.RenameQuestionBankFolderRequest;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import com.ruan.jobagent.service.QuestionBankAiService;
import com.ruan.jobagent.service.QuestionBankService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/question-bank")
public class QuestionBankController {

    private final QuestionBankService questionBankService;
    private final QuestionBankAiService questionBankAiService;

    public QuestionBankController(
            QuestionBankService questionBankService,
            QuestionBankAiService questionBankAiService) {
        this.questionBankService = questionBankService;
        this.questionBankAiService = questionBankAiService;
    }

    @PostMapping(value = "/folders", produces = "application/json;charset=UTF-8")
    public QuestionBankFolderResponse createFolder(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody CreateQuestionBankFolderRequest request) {
        return questionBankService.createFolder(userId, request);
    }

    @GetMapping(value = "/folders", produces = "application/json;charset=UTF-8")
    public List<QuestionBankFolderResponse> getFolderTree(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return questionBankService.getFolderTree(userId);
    }

    @PutMapping(value = "/folders/{id}", produces = "application/json;charset=UTF-8")
    public QuestionBankFolderResponse renameFolder(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody RenameQuestionBankFolderRequest request) {
        return questionBankService.renameFolder(userId, id, request);
    }

    @PostMapping(value = "/questions", produces = "application/json;charset=UTF-8")
    public PersonalQuestionResponse addQuestion(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody CreatePersonalQuestionRequest request) {
        return questionBankService.addQuestion(userId, request);
    }

    @GetMapping(value = "/folders/{folderId}/questions", produces = "application/json;charset=UTF-8")
    public List<PersonalQuestionResponse> getQuestions(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long folderId) {
        return questionBankService.getQuestions(userId, folderId);
    }

    @DeleteMapping(value = "/questions/{id}", produces = "application/json;charset=UTF-8")
    public DeletePersonalQuestionResponse deleteQuestion(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id) {
        return questionBankService.deleteQuestion(userId, id);
    }

    @PostMapping(value = "/import/text", produces = "application/json;charset=UTF-8")
    public QuestionTextImportResult importText(
            @Valid @RequestBody QuestionTextImportRequest request) {
        return questionBankAiService.importText(request.getText());
    }
}
