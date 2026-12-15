package com.trackly.trackly_backend.job.repository;

import com.trackly.trackly_backend.job.entity.JobStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobStatusHistoryRepository extends JpaRepository<JobStatusHistory, UUID> {
    List<JobStatusHistory> findByJobIdOrderByCreatedAtAsc(UUID jobId);
}
