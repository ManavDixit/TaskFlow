package com.taskflow.jobs.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.jobs.dto.ClaimJobResponse;
import com.taskflow.jobs.entity.JobRun;

import com.taskflow.jobs.service.JobClaimService;

import lombok.RequiredArgsConstructor;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/internal/v1/jobs")
@RequiredArgsConstructor
public class InternalJobController {
    private final JobClaimService jobClaimService;


    //api called by scheduler to get job availble for scheduling
    @PostMapping("/claim")
    public ResponseEntity<ClaimJobResponse> claimJob() {
        Optional<JobRun> optionalJobRun=jobClaimService.claimNextJob();
        if(optionalJobRun.isEmpty()) return ResponseEntity.noContent().build();
        JobRun run=optionalJobRun.get();
        return ResponseEntity.ok(ClaimJobResponse.from(run));

    }

    
}
