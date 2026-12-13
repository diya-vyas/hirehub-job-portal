package com.jobportal.dto;

import com.jobportal.enums.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JobRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String location,
        Integer salaryMin,
        Integer salaryMax,
        @NotNull JobType jobType,
        String skillsRequired
) {}
