package com.agilesh.jobapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.agilesh.jobapp.dto.JobPostMapper;
import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

@Service
public class JobService {

    private final JobRepo repo;
    private final JobPostMapper mapper;

    public JobService(JobRepo repo, JobPostMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public List<JobPostResponseDTO> getAllJobs() {
        return mapper.toResponseList(repo.findAll());
    }

    public JobPostResponseDTO getJobById(int id) {
        return mapper.toResponse(repo.findById(id).orElse(null));
    }

    public JobPostResponseDTO addJob(JobPostRequestDTO request) {
        JobPost saved = repo.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    public JobPostResponseDTO updateJob(int id, JobPostRequestDTO request) {
        JobPost existing = repo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        mapper.apply(request, existing);
        return mapper.toResponse(repo.save(existing));
    }

    public boolean deleteJob(int id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
