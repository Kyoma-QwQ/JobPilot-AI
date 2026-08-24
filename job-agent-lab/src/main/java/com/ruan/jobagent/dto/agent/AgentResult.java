package com.ruan.jobagent.dto.agent;

import com.ruan.jobagent.dto.interview.QuestionResult;
import com.ruan.jobagent.dto.job.JobResult;
import com.ruan.jobagent.dto.job.PrepareResult;

import java.util.List;

public record AgentResult(
        JobResult job,
        QuestionResult question,
        PrepareResult prepare,
        List<String> steps,
        String conversationId) {

    public AgentResult {
        steps = steps == null ? List.of() : List.copyOf(steps);
    }

    public AgentResult(JobResult job, QuestionResult question, PrepareResult prepare) {
        this(job, question, prepare, List.of(), null);
    }

    public AgentResult(JobResult job, QuestionResult question, PrepareResult prepare, List<String> steps) {
        this(job, question, prepare, steps, null);
    }
}
