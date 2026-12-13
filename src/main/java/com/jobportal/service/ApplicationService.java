package com.jobportal.service;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplyRequest;
import com.jobportal.entity.Application;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ForbiddenException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final CandidateProfileRepository profileRepository;

    public ApplicationResponse apply(String candidateEmail, Long jobId, ApplyRequest req) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is closed for applications");
        }
        CandidateProfile profile = profileRepository.findByUserEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
        if (profile.getResumePath() == null) {
            throw new BadRequestException("Upload your resume before applying");
        }
        if (applicationRepository.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
            throw new BadRequestException("You have already applied to this job");
        }

        Application application = new Application();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setCoverLetter(req == null ? null : req.coverLetter());
        application.setResumePath(profile.getResumePath());
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String candidateEmail) {
        return applicationRepository.findByCandidateEmailOrderByAppliedAtDesc(candidateEmail)
                .stream().map(ApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForJob(String recruiterEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + jobId));
        if (!job.getCompany().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only view applications for your own jobs");
        }
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId)
                .stream().map(ApplicationResponse::from).toList();
    }

    public ApplicationResponse updateStatus(String recruiterEmail, Long applicationId, ApplicationStatus newStatus) {
        Application application = findOwnedApplication(recruiterEmail, applicationId);
        ApplicationStatus current = application.getStatus();
        if (current == ApplicationStatus.SELECTED || current == ApplicationStatus.REJECTED) {
            throw new BadRequestException("Application is already finalized: " + current);
        }
        application.setStatus(newStatus);
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public String getResumeFileName(String recruiterEmail, Long applicationId) {
        Application application = findOwnedApplication(recruiterEmail, applicationId);
        if (application.getResumePath() == null) {
            throw new ResourceNotFoundException("No resume attached to this application");
        }
        return application.getResumePath();
    }

    private Application findOwnedApplication(String recruiterEmail, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));
        if (!application.getJob().getCompany().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("This application does not belong to your jobs");
        }
        return application;
    }
}
