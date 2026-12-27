package com.taskflow.jobs.dto;

import java.time.Instant;
import java.util.Map;

import com.taskflow.jobs.enums.JobType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
public class CreateJobRequest {
    
    @NotNull (message = "Job type cannot be null")
    private JobType type;

    @NotEmpty (message = "Payload cannot be empty")
    private Map<String,Object> payload;

    private Instant scheduledAt;

    @Min (value = 0, message = "Max retries cannot be negative")
    @Max(value=10 , message = "Max retries cannot be greater than 10")
    private Integer maxRetries; 


}
