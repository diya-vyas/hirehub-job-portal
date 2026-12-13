package com.jobportal.service;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplyRequest;
import com.jobportal.entity.*;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.Role;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ForbiddenException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock ApplicationRepository applicationRepository;
    @Mock JobRepository jobRepository;
    @Mock UserRepository userRepository;
    @Mock CandidateProfileRepository profileRepository;
    @InjectMocks ApplicationService service;

    private User candidate;
    private User recruiter;
    private Job job;
    private CandidateProfile profile;

    @BeforeEach
    void setUp() {
        candidate = new User();
        candidate.setId(1L);
        candidate.setName("Asha");
        candidate.setEmail("asha@test.com");
        candidate.setRole(Role.CANDIDATE);

        recruiter = new User();
        recruiter.setId(2L);
        recruiter.setEmail("hr@acme.com");
        recruiter.setRole(Role.RECRUITER);

        Company company = new Company();
        company.setName("Acme");
        company.setRecruiter(recruiter);

        job = new Job();
        job.setId(10L);
        job.setTitle("Java Developer");
        job.setCompany(company);
        job.setStatus(JobStatus.OPEN);

        profile = new CandidateProfile();
        profile.setUser(candidate);
        profile.setResumePath("resume.pdf");
    }

    @Test
    void apply_success() {
        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(profileRepository.findByUserEmail("asha@test.com")).thenReturn(Optional.of(profile));
        when(applicationRepository.existsByJobIdAndCandidateId(10L, 1L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        ApplicationResponse res = service.apply("asha@test.com", 10L, new ApplyRequest("Hire me"));

        assertEquals(ApplicationStatus.APPLIED, res.status());
        assertEquals("Java Developer", res.jobTitle());
    }

    @Test
    void apply_duplicate_throws() {
        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(profileRepository.findByUserEmail("asha@test.com")).thenReturn(Optional.of(profile));
        when(applicationRepository.existsByJobIdAndCandidateId(10L, 1L)).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> service.apply("asha@test.com", 10L, new ApplyRequest(null)));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void apply_closedJob_throws() {
        job.setStatus(JobStatus.CLOSED);
        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));

        assertThrows(BadRequestException.class,
                () -> service.apply("asha@test.com", 10L, new ApplyRequest(null)));
    }

    @Test
    void apply_withoutResume_throws() {
        profile.setResumePath(null);
        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(profileRepository.findByUserEmail("asha@test.com")).thenReturn(Optional.of(profile));

        assertThrows(BadRequestException.class,
                () -> service.apply("asha@test.com", 10L, new ApplyRequest(null)));
    }

    @Test
    void updateStatus_byOtherRecruiter_isForbidden() {
        Application app = new Application();
        app.setJob(job);
        app.setCandidate(candidate);
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app));

        assertThrows(ForbiddenException.class,
                () -> service.updateStatus("other@corp.com", 5L, ApplicationStatus.SHORTLISTED));
    }

    @Test
    void updateStatus_byOwner_succeeds() {
        Application app = new Application();
        app.setJob(job);
        app.setCandidate(candidate);
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        ApplicationResponse res = service.updateStatus("hr@acme.com", 5L, ApplicationStatus.SHORTLISTED);

        assertEquals(ApplicationStatus.SHORTLISTED, res.status());
    }

    @Test
    void updateStatus_finalizedApplication_throws() {
        Application app = new Application();
        app.setJob(job);
        app.setCandidate(candidate);
        app.setStatus(ApplicationStatus.REJECTED);
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app));

        assertThrows(BadRequestException.class,
                () -> service.updateStatus("hr@acme.com", 5L, ApplicationStatus.INTERVIEW));
    }
}
