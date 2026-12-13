package com.jobportal.repository;

import com.jobportal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);
    List<Application> findByCandidateEmailOrderByAppliedAtDesc(String email);
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);
}
