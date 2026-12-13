package com.jobportal.service;

import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.LoginRequest;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.Company;
import com.jobportal.entity.User;
import com.jobportal.enums.Role;
import com.jobportal.exception.BadRequestException;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CandidateProfileRepository profileRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("Cannot register as ADMIN");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new BadRequestException("Email already registered");
        }
        if (req.role() == Role.RECRUITER && (req.companyName() == null || req.companyName().isBlank())) {
            throw new BadRequestException("Company name is required for recruiters");
        }

        User user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        userRepository.save(user);

        if (req.role() == Role.RECRUITER) {
            Company company = new Company();
            company.setName(req.companyName());
            company.setLocation(req.companyLocation());
            company.setDescription(req.companyDescription());
            company.setRecruiter(user);
            companyRepository.save(company);
        } else {
            CandidateProfile profile = new CandidateProfile();
            profile.setUser(user);
            profileRepository.save(profile);
        }

        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().name()),
                user.getName(), user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadRequestException("User not found"));
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().name()),
                user.getName(), user.getEmail(), user.getRole().name());
    }
}
