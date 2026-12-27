package com.taskflow.jobs.repository;

import com.taskflow.jobs.entity.Job;
import com.taskflow.jobs.enums.JobStatus;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepo extends JpaRepository<Job, UUID> {
    public List<Job> findByStatus(JobStatus status);

    public List<Job> findByStatusAndScheduledAtLessThanEqual(JobStatus status, java.time.Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM Job j WHERE j.id = :id")
    public Optional<Job> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = """
    select * from JOBS
    Where status='SCHEDULED'
    AND scheduled_at<=NOW()
    order by scheduled_at,id
    Limit 1
    For update skip locked
    """, nativeQuery = true)
    public Optional<Job> findNextJobForUpdate();

}
