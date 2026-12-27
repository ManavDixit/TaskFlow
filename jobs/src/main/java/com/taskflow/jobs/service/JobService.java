package com.taskflow.jobs.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.taskflow.jobs.entity.Job;
import com.taskflow.jobs.enums.JobStatus;
import com.taskflow.jobs.dto.CreateJobRequest;
import com.taskflow.jobs.dto.JobResponse;
import com.taskflow.jobs.repository.JobRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepo jobRepo;

    public JobResponse createJob(CreateJobRequest request) {
        Job job = new Job();
        job.setType(request.getType());
        job.setPayload(request.getPayload());
        if (request.getMaxRetries() != null) {
            job.setMaxRetries(request.getMaxRetries());
        }

        Instant now = Instant.now();
        Instant scheduledAt = request.getScheduledAt();

        if (scheduledAt == null) {
            scheduledAt = now;
        } else if (scheduledAt.isBefore(now.minusSeconds(30))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled time cannot be more than 30 seconds in the past");
        } else if (scheduledAt.isBefore(now)) {
            scheduledAt = now;
        }

        job.setScheduledAt(scheduledAt);
        Job savedJob = jobRepo.save(job);
        return JobResponse.from(savedJob);
    }

    public JobResponse getJobById(UUID jobId) {
        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse cancelJob(UUID jobId) {
        //using findById with lock
        Job job = jobRepo.findByIdForUpdate(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));

        if(job.getStatus()==JobStatus.CANCELLED){
            return JobResponse.from(job);
        }
        if (job.getStatus() == JobStatus.SUCCESS ||
            job.getStatus() == JobStatus.FAILED ||
            job.getStatus() == JobStatus.RUNNING ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot cancel a completed or running job");
        }

        job.setStatus(JobStatus.CANCELLED);
        Job updatedJob = jobRepo.save(job);
        return JobResponse.from(updatedJob);
    }

    
}
