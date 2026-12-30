package com.taskflow.scheduler.service;

import com.taskflow.scheduler.client.JobClient;
import com.taskflow.scheduler.dto.ClaimJobResponse;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@AllArgsConstructor
public class JobPollingService {

    private final JobClient  jobClient;
    @Scheduled(fixedDelay = 1000)
    public void pollJobs(){
        Optional<ClaimJobResponse> optionalClaimJobResponse=jobClient.claimJob();
        if(optionalClaimJobResponse.isPresent()){
            ClaimJobResponse claimJobResponse=optionalClaimJobResponse.get();
            System.out.println(Instant.now()+" fetched "+claimJobResponse.jobId()+":"+claimJobResponse.runId()+":"+claimJobResponse.type());
        }
    }

}
