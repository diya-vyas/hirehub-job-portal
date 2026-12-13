package com.jobportal.dto;

import com.jobportal.entity.CandidateProfile;

public record ProfileResponse(String name, String email, String skills,
                              Integer experienceYears, String education, boolean resumeUploaded) {
    public static ProfileResponse from(CandidateProfile p) {
        return new ProfileResponse(p.getUser().getName(), p.getUser().getEmail(), p.getSkills(),
                p.getExperienceYears(), p.getEducation(), p.getResumePath() != null);
    }
}
