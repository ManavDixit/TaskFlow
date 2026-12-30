package com.taskflow.scheduler.service;

import com.taskflow.scheduler.client.JobClient;
import com.taskflow.scheduler.dto.ClaimJobResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class JobPollingService {

    private final JobClient jobClient;
    private final TaskScheduler taskScheduler;
    private int consecutiveFailures = 0;

    //start polling on application start
    @EventListener(ApplicationReadyEvent.class)
    public void startPolling() {
        taskScheduler.schedule(this::pollJobs, Instant.now());
    }

    public void pollJobs() {
        try {
            Optional<ClaimJobResponse> optionalClaimJobResponse = jobClient.claimJob();
            if (optionalClaimJobResponse.isPresent()) {
                ClaimJobResponse claimJobResponse = optionalClaimJobResponse.get();
                System.out.println(Instant.now() + " fetched " + claimJobResponse.jobId() + ":" + claimJobResponse.runId() + ":" + claimJobResponse.type());
            }
            consecutiveFailures = 0;
        } catch (ResourceAccessException e) {
            System.out.println("Job service unavailable");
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
