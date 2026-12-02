package com.agilesh.jobapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.service.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @GetMapping
    public List<JobPostResponseDTO> getAllJobs() {
        return service.getAllJobs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobPostResponseDTO> getJobById(@PathVariable int id) {
        JobPostResponseDTO job = service.getJobById(id);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(job);
    }

    @PostMapping
    public ResponseEntity<JobPostResponseDTO> addJob(@Valid @RequestBody JobPostRequestDTO jobPost) {
        JobPostResponseDTO saved = service.addJob(jobPost);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobPostResponseDTO> updateJob(@PathVariable int id,
            @Valid @RequestBody JobPostRequestDTO jobPost) {
        JobPostResponseDTO updated = service.updateJob(id, jobPost);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable int id) {
        boolean deleted = service.deleteJob(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
