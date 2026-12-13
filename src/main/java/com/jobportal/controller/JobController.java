package com.jobportal.controller;

import com.jobportal.dto.JobResponse;
import com.jobportal.enums.JobType;
import com.jobportal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/** Public endpoints: anyone can browse open jobs. */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public Page<JobResponse> search(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String location,
                                    @RequestParam(required = false) JobType type,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return jobService.search(keyword, location, type,
                PageRequest.of(page, Math.min(size, 50), Sort.by("postedAt").descending()));
    }

    @GetMapping("/{id}")
    public JobResponse getById(@PathVariable Long id) {
        return jobService.getById(id);
    }
}
