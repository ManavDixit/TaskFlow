package com.taskflow.jobs.repository;
import com.taskflow.jobs.entity.JobRun;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRunRepo extends JpaRepository<JobRun, UUID> {
    public List<JobRun> findByJob_IdOrderByAttemptNumberDesc(UUID jobId);
}
