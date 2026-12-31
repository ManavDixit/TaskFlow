package com.taskflow.jobs.service;


import com.taskflow.jobs.entity.JobRun;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "taskflow.scheduling.enabled",
        havingValue = "true"
)
public class JobPollingService {

    private final JobClaimService jobClaimService;
    private final TaskScheduler taskScheduler;
    private int consecutiveFailures = 0;

    //start polling on application start
    @EventListener(ApplicationReadyEvent.class)
    public void startPolling() {
        taskScheduler.schedule(this::pollJobs, Instant.now());
    }

    public void pollJobs() {
        try {
            Optional<JobRun> optionalClaimJobRun = jobClaimService.claimNextJob();
            if (optionalClaimJobRun.isPresent()) {
                JobRun jobRun = optionalClaimJobRun.get();
                System.out.println(Instant.now() + " claimed " + jobRun.getId());
            }
            consecutiveFailures = 0;
        } catch (DataAccessException | TransactionException e) {
            System.err.println("Job claiming failed: " + e.getClass().getSimpleName());
            consecutiveFailures = Math.min(6, consecutiveFailures + 1);
        } finally {

            long delay;
            if (consecutiveFailures == 0) {
                delay = 1;
                delay *= 1000;
            } else {
                delay = Math.min(30, (1 << (consecutiveFailures - 1)));
                delay *= 1000;
                //jitter
                delay = delay / 2 + ThreadLocalRandom.current().nextLong(0, delay / 2);
            }
            taskScheduler.schedule(this::pollJobs, Instant.now().plusMillis(delay));
        }

    }

}


