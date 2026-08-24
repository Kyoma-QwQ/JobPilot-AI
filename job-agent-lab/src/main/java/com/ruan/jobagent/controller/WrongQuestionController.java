package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.wrongquestion.CreateWrongQuestionRequest;
import com.ruan.jobagent.dto.wrongquestion.DeleteWrongQuestionResponse;
import com.ruan.jobagent.dto.interview.AnswerEvaluationResult;
import com.ruan.jobagent.dto.wrongquestion.WrongQuestionAnswerRequest;
import com.ruan.jobagent.dto.wrongquestion.WrongBookAnalysisResult;
import com.ruan.jobagent.dto.wrongquestion.WrongQuestionResponse;
import com.ruan.jobagent.entity.WrongQuestion;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import com.ruan.jobagent.service.JobAgentService;
import com.ruan.jobagent.service.WrongQuestionAnalysisService;
import com.ruan.jobagent.service.WrongQuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/wrong-questions")
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;
    private final JobAgentService jobAgentService;
    private final WrongQuestionAnalysisService wrongQuestionAnalysisService;

    public WrongQuestionController(
            WrongQuestionService wrongQuestionService,
            JobAgentService jobAgentService,
            WrongQuestionAnalysisService wrongQuestionAnalysisService) {
        this.wrongQuestionService = wrongQuestionService;
        this.jobAgentService = jobAgentService;
        this.wrongQuestionAnalysisService = wrongQuestionAnalysisService;
    }

    @PostMapping(produces = "application/json;charset=UTF-8")
    public WrongQuestionResponse add(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody CreateWrongQuestionRequest request) {
        return wrongQuestionService.add(userId, request);
    }

    @GetMapping(produces = "application/json;charset=UTF-8")
    public List<WrongQuestionResponse> getList(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam(defaultValue = "createdAtDesc") String sort) {
        return wrongQuestionService.getList(userId, sort);
    }

    @PostMapping(value = "/analyze", produces = "application/json;charset=UTF-8")
    public WrongBookAnalysisResult analyze(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return wrongQuestionAnalysisService.analyze(userId);
    }

    @PostMapping(value = "/{id}/evaluate", produces = "application/json;charset=UTF-8")
    public AnswerEvaluationResult evaluate(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody WrongQuestionAnswerRequest request) {
        WrongQuestion wrongQuestion = wrongQuestionService.getForEvaluation(userId, id);
        return jobAgentService.evaluateAnswer(
                userId,
                wrongQuestion.getQuestion(),
                wrongQuestion.getDifficulty(),
                wrongQuestion.getKnowledgePoint(),
                request.getUserAnswer());
    }

    @DeleteMapping(value = "/{id}", produces = "application/json;charset=UTF-8")
    public DeleteWrongQuestionResponse delete(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long id) {
        return wrongQuestionService.delete(userId, id);
    }
}
