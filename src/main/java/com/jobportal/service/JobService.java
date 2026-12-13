package com.jobportal.service;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.JobType;
import com.jobportal.exception.ForbiddenException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    @Transactional(readOnly = true)
    public Page<JobResponse> search(String keyword, String location, JobType type, Pageable pageable) {
        Specification<Job> spec = (root, q, cb) -> cb.equal(root.get("status"), JobStatus.OPEN);

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("skillsRequired")), like)));
        }
        if (location != null && !location.isBlank()) {
            String loc = location.toLowerCase();
            spec = spec.and((root, q, cb) -> cb.equal(cb.lower(root.get("location")), loc));
        }
        if (type != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("jobType"), type));
        }
        return jobRepository.findAll(spec, pageable).map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        return JobResponse.from(findJob(id));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getRecruiterJobs(String recruiterEmail) {
        return jobRepository.findByCompanyRecruiterEmailOrderByPostedAtDesc(recruiterEmail)
                .stream().map(JobResponse::from).toList();
    }

    public JobResponse create(String recruiterEmail, JobRequest req) {
        Company company = companyRepository.findByRecruiterEmail(recruiterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        Job job = new Job();
        copy(req, job);
        job.setCompany(company);
        job.setStatus(JobStatus.OPEN);
        return JobResponse.from(jobRepository.save(job));
    }

    public JobResponse update(String recruiterEmail, Long id, JobRequest req) {
        Job job = findOwnedJob(recruiterEmail, id);
        copy(req, job);
        return JobResponse.from(jobRepository.save(job));
    }

    /** "Deleting" a job closes it so existing applications are preserved. */
    public void close(String recruiterEmail, Long id) {
        Job job = findOwnedJob(recruiterEmail, id);
        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }

    private Job findJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + id));
    }

    private Job findOwnedJob(String recruiterEmail, Long id) {
        Job job = findJob(id);
        if (!job.getCompany().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ForbiddenException("You can only manage your own jobs");
        }
        return job;
    }

    private void copy(JobRequest req, Job job) {
        job.setTitle(req.title());
        job.setDescription(req.description());
        job.setLocation(req.location());
        job.setSalaryMin(req.salaryMin());
        job.setSalaryMax(req.salaryMax());
        job.setJobType(req.jobType());
        job.setSkillsRequired(req.skillsRequired());
    }
}
