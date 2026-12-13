package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.util.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterController {

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final FileStorageService fileStorageService;

    @PostMapping("/jobs")
    public ResponseEntity<JobResponse> createJob(Authentication auth, @Valid @RequestBody JobRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(auth.getName(), req));
    }

    @GetMapping("/jobs")
    public List<JobResponse> myJobs(Authentication auth) {
        return jobService.getRecruiterJobs(auth.getName());
    }

    @PutMapping("/jobs/{id}")
    public JobResponse updateJob(Authentication auth, @PathVariable Long id, @Valid @RequestBody JobRequest req) {
        return jobService.update(auth.getName(), id, req);
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> closeJob(Authentication auth, @PathVariable Long id) {
        jobService.close(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/jobs/{id}/applications")
    public List<ApplicationResponse> applications(Authentication auth, @PathVariable Long id) {
        return applicationService.getApplicationsForJob(auth.getName(), id);
    }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse updateStatus(Authentication auth, @PathVariable Long id,
                                            @Valid @RequestBody StatusUpdateRequest req) {
        return applicationService.updateStatus(auth.getName(), id, req.status());
    }

    @GetMapping("/applications/{id}/resume")
    public ResponseEntity<Resource> downloadResume(Authentication auth, @PathVariable Long id) {
        String fileName = applicationService.getResumeFileName(auth.getName(), id);
        Resource resource = fileStorageService.load(fileName);
        MediaType type = fileName.endsWith(".pdf")
                ? MediaType.APPLICATION_PDF
                : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume-" + id + "-" + fileName + "\"")
                .body(resource);
    }
}
