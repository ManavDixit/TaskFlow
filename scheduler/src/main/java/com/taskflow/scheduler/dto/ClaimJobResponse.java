package com.taskflow.scheduler.dto;

import java.util.Map;
import java.util.UUID;

public record ClaimJobResponse(UUID jobId, UUID runId, String type, Map<String, Object> payload,int attemptNumber) {
}
