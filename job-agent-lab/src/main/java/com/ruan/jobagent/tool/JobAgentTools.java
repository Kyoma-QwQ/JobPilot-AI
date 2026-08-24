package com.ruan.jobagent.tool;

import com.ruan.jobagent.dto.agent.AgentResult;
import com.ruan.jobagent.dto.job.JobResult;
import com.ruan.jobagent.dto.job.PrepareResult;
import com.ruan.jobagent.dto.interview.QuestionResult;
import com.ruan.jobagent.service.JobAgentService;
import org.springframework.ai.tool.annotation.Tool;

import java.util.ArrayList;
import java.util.List;

public class JobAgentTools {

    private final JobAgentService jobAgentService;
    private final String jobDescription;
    private final String userGoal;
    private final List<String> steps = new ArrayList<>();

    private JobResult analyzedJob;
    private JobResult jobResult;
    private QuestionResult questionResult;
    private PrepareResult prepareResult;

    public JobAgentTools(JobAgentService jobAgentService, String jobDescription, String userGoal) {
        this.jobAgentService = jobAgentService;
        this.jobDescription = jobDescription;
        this.userGoal = userGoal;
    }

    @Tool(
            name = "analyze_job_requirements",
            description = "分析当前岗位描述，提取岗位名称、核心技能、工作职责和任职要求。用户要求分析岗位、了解岗位要求或完成全部求职分析时调用。"
    )
    public synchronized JobResult analyzeJobRequirements() {
        if (jobResult == null) {
            jobResult = getAnalyzedJob();
            steps.add("岗位要求分析");
        }
        return jobResult;
    }

    @Tool(
            name = "generate_targeted_interview_questions",
            description = "根据当前岗位描述生成针对性的面试题，包含题型、难度、题目内容和参考答案。用户要求面试题或完成全部求职分析时调用。"
    )
    public synchronized QuestionResult generateTargetedInterviewQuestions() {
        if (questionResult == null) {
            questionResult = jobAgentService.makeQuestion(getAnalyzedJob(), userGoal);
            steps.add("面试题生成");
        }
        return questionResult;
    }

    @Tool(
            name = "generate_preparation_advice",
            description = "根据当前岗位描述生成复习重点、项目准备建议和面试技巧。用户询问如何准备、准备建议或要求完成全部求职分析时调用。"
    )
    public synchronized PrepareResult generatePreparationAdvice() {
        if (prepareResult == null) {
            prepareResult = jobAgentService.makePrepare(getAnalyzedJob(), userGoal);
            steps.add("准备建议生成");
        }
        return prepareResult;
    }

    public boolean hasExecutedTools() {
        return !steps.isEmpty();
    }

    public AgentResult getResult() {
        return new AgentResult(jobResult, questionResult, prepareResult, steps);
    }

    private JobResult getAnalyzedJob() {
        if (analyzedJob == null) {
            analyzedJob = jobAgentService.thinkJob(jobDescription, userGoal);
        }
        return analyzedJob;
    }
}
