package com.jobportal.service;

import com.jobportal.dto.ProfileRequest;
import com.jobportal.dto.ProfileResponse;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateService {

    private final CandidateProfileRepository profileRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {
        return ProfileResponse.from(find(email));
    }

    public ProfileResponse updateProfile(String email, ProfileRequest req) {
        CandidateProfile profile = find(email);
        profile.setSkills(req.skills());
        profile.setExperienceYears(req.experienceYears());
        profile.setEducation(req.education());
        return ProfileResponse.from(profileRepository.save(profile));
    }

    public ProfileResponse uploadResume(String email, MultipartFile file) {
        CandidateProfile profile = find(email);
        profile.setResumePath(fileStorageService.store(file));
        return ProfileResponse.from(profileRepository.save(profile));
    }

    private CandidateProfile find(String email) {
        return profileRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }
}
