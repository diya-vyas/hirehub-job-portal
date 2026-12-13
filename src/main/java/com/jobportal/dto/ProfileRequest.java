package com.jobportal.dto;

import jakarta.validation.constraints.Min;

public record ProfileRequest(String skills, @Min(0) Integer experienceYears, String education) {}
