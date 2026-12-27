package com.taskflow.jobs.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.taskflow.jobs.entity.Job;
import com.taskflow.jobs.entity.JobRun;
import com.taskflow.jobs.enums.JobRunStatus;
import com.taskflow.jobs.enums.JobStatus;
import com.taskflow.jobs.repository.JobRepo;
import com.taskflow.jobs.repository.JobRunRepo;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class JobClaimService {
    
    private JobRepo jobRepo;
    private JobRunRepo jobRunRepo;

    @Transactional
    public Optional<JobRun> claimNextJob(){
        Optional<Job> optionalJob = jobRepo.findNextJobForUpdate();
        if(optionalJob.isEmpty()) return Optional.empty();

        //set job to running
        Job job=optionalJob.get();
        job.setStatus(JobStatus.RUNNING);

        //create jobRun
        JobRun run=new JobRun();
        run.setJob(job);
        run.setStatus(JobRunStatus.RUNNING);
        run.setStartedAt(Instant.now());
        run.setAttemptNumber(job.getRetryCount()+1);
        JobRun savedRun=jobRunRepo.save(run);
        return Optional.of(savedRun);
    }

}
