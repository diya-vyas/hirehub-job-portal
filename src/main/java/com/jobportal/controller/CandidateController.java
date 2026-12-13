package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;
    private final ApplicationService applicationService;

    @GetMapping("/candidate/profile")
    public ProfileResponse getProfile(Authentication auth) {
        return candidateService.getProfile(auth.getName());
    }

    @PutMapping("/candidate/profile")
    public ProfileResponse updateProfile(Authentication auth, @Valid @RequestBody ProfileRequest req) {
        return candidateService.updateProfile(auth.getName(), req);
    }

    @PostMapping(value = "/candidate/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfileResponse uploadResume(Authentication auth, @RequestParam("file") MultipartFile file) {
        return candidateService.uploadResume(auth.getName(), file);
    }

    @GetMapping("/candidate/applications")
    public List<ApplicationResponse> myApplications(Authentication auth) {
        return applicationService.getMyApplications(auth.getName());
    }

    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> apply(Authentication auth, @PathVariable Long jobId,
                                                     @Valid @RequestBody(required = false) ApplyRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(auth.getName(), jobId, req));
    }
}
