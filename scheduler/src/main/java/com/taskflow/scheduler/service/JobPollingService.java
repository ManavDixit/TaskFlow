package com.taskflow.scheduler.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JobPollingService {

    @Scheduled(fixedDelay = 1000)
    public void pollJobs(){
        System.out.println(Instant.now()+" fetching jobs");
    }

}
