package com.ruan.jobagent.controller;

import com.ruan.jobagent.dto.agent.AgentRequest;
import com.ruan.jobagent.dto.agent.AgentResult;
import com.ruan.jobagent.dto.agent.AgentChatRequest;
import com.ruan.jobagent.dto.agent.AgentChatResponse;
import com.ruan.jobagent.dto.interview.AnswerEvaluationRequest;
import com.ruan.jobagent.dto.interview.AnswerEvaluationResult;
import com.ruan.jobagent.dto.job.JobAnalyzeRequest;
import com.ruan.jobagent.dto.job.JobAnalyzeResult;
import com.ruan.jobagent.dto.job.JobDetailRequest;
import com.ruan.jobagent.dto.job.JobDetailResult;
import com.ruan.jobagent.dto.job.JobRecommendationResult;
import com.ruan.jobagent.dto.job.JobResult;
import com.ruan.jobagent.dto.job.PrepareResult;
import com.ruan.jobagent.dto.interview.QuestionResult;
import com.ruan.jobagent.dto.job.TechStackRecommendRequest;
import com.ruan.jobagent.service.JobAgentService;
import com.ruan.jobagent.interceptor.JwtAuthenticationInterceptor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobAgentController {

    private final JobAgentService jobAgentService;

    public JobAgentController(JobAgentService jobAgentService) {
        this.jobAgentService = jobAgentService;
    }

    @PostMapping(value = "/analyze", produces = "application/json;charset=UTF-8")
    public JobAnalyzeResult analyzeJob(@Valid @RequestBody JobAnalyzeRequest request) {
        return jobAgentService.thinkJob(request.getJobDescription());
    }

    @PostMapping(value = "/recommend", produces = "application/json;charset=UTF-8")
    public JobRecommendationResult recommendJobs(
            @Valid @RequestBody TechStackRecommendRequest request) {
        return jobAgentService.recommendJobs(request.getTechStack());
    }

    @PostMapping(value = "/job-detail", produces = "application/json;charset=UTF-8")
    public JobDetailResult getJobDetail(@Valid @RequestBody JobDetailRequest request) {
        return jobAgentService.getJobDetail(request.getJobName(), request.getTechStack());
    }

    @PostMapping(value = "/evaluate-answer", produces = "application/json;charset=UTF-8")
    public AnswerEvaluationResult evaluateAnswer(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody AnswerEvaluationRequest request) {
        return jobAgentService.evaluateAnswer(
                userId,
                request.getQuestion(),
                request.getDifficulty(),
                request.getKnowledgePoint(),
                request.getUserAnswer());
    }

    @PostMapping(value = "/question", produces = "application/json;charset=UTF-8")
    public QuestionResult makeQuestion(@RequestBody JobResult job) {
        return jobAgentService.makeQuestion(job);
    }

    @PostMapping(value = "/prepare", produces = "application/json;charset=UTF-8")
    public PrepareResult makePrepare(@RequestBody JobResult job) {
        return jobAgentService.makePrepare(job);
    }

    @PostMapping(value = "/agent", produces = "application/json;charset=UTF-8")
    public AgentResult runAgent(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody AgentRequest request) {
        return jobAgentService.runAgent(userId, request.getJobDescription(), request.getGoal());
    }

    @PostMapping(value = "/api/agent/chat", produces = "application/json;charset=UTF-8")
    public AgentChatResponse continueChat(
            @RequestAttribute(JwtAuthenticationInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody AgentChatRequest request) {
        return jobAgentService.continueChat(userId, request);
    }
}

