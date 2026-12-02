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

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.service.job.JobService;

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
    public JobPostResponseDTO getJobById(@PathVariable int id) {
        return service.getJobById(id);
    }

    @PostMapping
    public ResponseEntity<JobPostResponseDTO> addJob(@Valid @RequestBody JobPostRequestDTO request) {
        JobPostResponseDTO saved = service.addJob(request);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public JobPostResponseDTO updateJob(@PathVariable int id, @Valid @RequestBody JobPostRequestDTO request) {
        return service.updateJob(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable int id) {
        service.deleteJob(id);
        return ResponseEntity.noContent().build();
    }
}
