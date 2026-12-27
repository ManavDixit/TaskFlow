package com.taskflow.jobs.dto;

import java.time.Instant;
import java.util.UUID;

import com.taskflow.jobs.entity.Job;
import com.taskflow.jobs.enums.JobStatus;
import com.taskflow.jobs.enums.JobType;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JobResponse {

    private UUID id;
    private JobType type;
    private JobStatus status;
    private Instant scheduledAt;
    private Instant createdAt;
    private Integer maxRetries;
    private Integer retryCount;

    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getType(),
                job.getStatus(),
                job.getScheduledAt(),
                job.getCreatedAt(),
                job.getMaxRetries(),
                job.getRetryCount());
    }
}
