package com.trackly.trackly_backend.job.controller;

import com.trackly.trackly_backend.job.dto.CreateJobRequest;
import com.trackly.trackly_backend.job.dto.JobPageResponse;
import com.trackly.trackly_backend.job.dto.JobResponse;
import com.trackly.trackly_backend.job.dto.UpdateJobStatusRequest;
import com.trackly.trackly_backend.job.enums.JobStatus;
import com.trackly.trackly_backend.job.exceptions.InvalidSortFieldException;
import com.trackly.trackly_backend.job.service.JobService;
import com.trackly.trackly_backend.user.entity.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;


@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt","updatedAt", "status", "appliedAt", "companyName", "jobTitle");


    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateJobRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        jobService.createJob(
                                currentUser.getId(),
                                request
                        )
                );
    }

    @PatchMapping("/{jobId}/status")
    public ResponseEntity<JobResponse> updateJobStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID jobId,
            @Valid @RequestBody UpdateJobStatusRequest request
            ){
        return ResponseEntity.ok(jobService.updateJobStatus(jobId,currentUser.getId(),request));
    }

    @GetMapping
    public ResponseEntity<JobPageResponse> getJobs(
            @AuthenticationPrincipal User currentUser,
            @RequestParam (required = false) JobStatus status,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
            @RequestParam(defaultValue = "10")  @Min(value = 1, message = "Page size must at least 1")
            @Max(value = 100, message = "page size must not be greater than 100") int size,
            @RequestParam (defaultValue = "createdAt") String sortBy,
            @RequestParam (defaultValue = "DESC") Sort.Direction direction
            ){


            if(!ALLOWED_SORT_FIELDS.contains(sortBy)){
                throw new InvalidSortFieldException(sortBy);
            }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy));

        return ResponseEntity.ok(
                jobService.getJobs(currentUser.getId(), status, pageable)
        );

    }
}
