package com.ruan.jobagent.dto.job;

import java.util.List;

public record JobResult(String jobName,List<String>skill,List<String> duty,List<String>need)
{

}
