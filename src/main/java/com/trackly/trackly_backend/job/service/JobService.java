package com.trackly.trackly_backend.job.service;

import com.trackly.trackly_backend.job.dto.CreateJobRequest;
import com.trackly.trackly_backend.job.dto.JobPageResponse;
import com.trackly.trackly_backend.job.dto.JobResponse;
import com.trackly.trackly_backend.job.dto.UpdateJobStatusRequest;
import com.trackly.trackly_backend.job.entity.Job;
import com.trackly.trackly_backend.job.entity.JobStatusHistory;
import com.trackly.trackly_backend.job.enums.JobStatus;
import com.trackly.trackly_backend.job.exceptions.JobNotFoundException;
import com.trackly.trackly_backend.job.repository.JobRepository;
import com.trackly.trackly_backend.job.repository.JobStatusHistoryRepository;
import com.trackly.trackly_backend.user.entity.User;
import com.trackly.trackly_backend.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobStatusHistoryRepository jobStatusHistoryRepository;

    @Transactional
    public JobResponse createJob(UUID userId, CreateJobRequest request){

        // Find the authenticated user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        JobStatus initialStatus = request.getStatus() != null ? request.getStatus(): JobStatus.SAVED;

        Job job = Job.builder()
                .user(user)
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .location(request.getLocation())
                .jobUrl(request.getJobUrl())
                .notes(request.getNotes())
                .status(initialStatus)
                .build();

            Job savedJob = jobRepository.save(job);
        JobStatusHistory history = new JobStatusHistory();
            history.setJob(savedJob);
            history.setPreviousStatus(null);
            history.setNewStatus(initialStatus);
            history.setReason(request.getReason());

            jobStatusHistoryRepository.save(history);

        return  toResponse(savedJob);



    }
    @Transactional
    public JobResponse updateJobStatus(UUID jobId, UUID userId, UpdateJobStatusRequest request){
        // 1. Find job belonging to the authenticated user
        Job job = jobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new JobNotFoundException());

        // 2. Capture the existing status
        JobStatus previousStatus = job.getStatus();

        // 3. Check whether the status has actually changed
        if (previousStatus != request.getStatus()) {

            // 4. Update the current job status
            job.setStatus(request.getStatus());

            // 5. Create a history record
            JobStatusHistory history = new JobStatusHistory();
            history.setJob(job);
            history.setPreviousStatus(previousStatus);
            history.setNewStatus(request.getStatus());
            history.setReason(request.getReason());

            // 6. Save the history record
            jobStatusHistoryRepository.save(history);
        }

        // We'll add the JobResponse mapping here later.
        return  toResponse(job);
    }

    private JobResponse toResponse(Job job){
        return JobResponse.builder()
                .id(job.getId())
                .companyName(job.getCompanyName())
                .jobTitle(job.getJobTitle())
                .jobUrl(job.getJobUrl())
                .location(job.getLocation())
                .status(job.getStatus())
                .notes(job.getNotes())
                .createdAt(job.getCreatedAt())
                .appliedAt(job.getAppliedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    public JobPageResponse getJobs(
            UUID userId,
            JobStatus status,
            Pageable pageable){

        Page<Job> jobs = (status == null)
                ? jobRepository.findByUserId(userId, pageable)
                : jobRepository.findByUserIdAndStatus(userId, status, pageable);

              Page<JobResponse> jobResponses=   jobs.map(this::toResponse);

              return toJobPageResponse(jobResponses);

    }

    private JobPageResponse toJobPageResponse(Page<JobResponse> page){
        return JobPageResponse.builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();

    }





}
