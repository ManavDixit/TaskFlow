package com.taskflow.jobs.dto;

import java.util.Map;
import java.util.UUID;

import com.taskflow.jobs.entity.Job;
import com.taskflow.jobs.entity.JobRun;
import com.taskflow.jobs.enums.JobType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ClaimJobResponse {
    private UUID jobId;
    private UUID runId;

    private JobType type;
    private Map<String,Object> payload;
    private Integer attemptNumber;
    public static ClaimJobResponse from(JobRun run){
        Job job=run.getJob();
        return new ClaimJobResponse(
            job.getId(),
            run.getId(),
            job.getType(),
            job.getPayload(),
            run.getAttemptNumber()
        );
        
    }
}
