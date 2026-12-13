package com.jobportal.dto;

import com.jobportal.entity.Job;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.JobType;

import java.time.LocalDateTime;

public record JobResponse(
        Long id, String title, String description, String location,
        Integer salaryMin, Integer salaryMax, JobType jobType,
        String skillsRequired, JobStatus status, String companyName,
        LocalDateTime postedAt
) {
    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(),
                j.getSalaryMin(), j.getSalaryMax(), j.getJobType(), j.getSkillsRequired(),
                j.getStatus(), j.getCompany().getName(), j.getPostedAt());
    }
}
