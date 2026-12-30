package com.taskflow.scheduler.client;


import com.taskflow.scheduler.dto.ClaimJobResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
@AllArgsConstructor
public class JobClient {
    private final RestClient restClient;

    public Optional<ClaimJobResponse> claimJob(){
        ResponseEntity<ClaimJobResponse> response=restClient.post()
                .uri("/internal/v1/jobs/claim")
                .retrieve()
                .toEntity(ClaimJobResponse.class);

        int status=response.getStatusCode().value();
        if (status==204) {
            return Optional.empty();
        }

        if (status==200 && response.getBody()!=null) {
            return Optional.of(response.getBody());
        }

        throw new IllegalStateException("Unexpected claim response: " + status);
    }
}
