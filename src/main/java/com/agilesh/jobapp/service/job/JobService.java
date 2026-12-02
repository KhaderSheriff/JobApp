package com.agilesh.jobapp.service.job;

import java.util.List;

import org.springframework.stereotype.Service;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.exception.JobNotFoundException;
import com.agilesh.jobapp.mapper.JobPostMapper;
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
        return mapper.toResponse(findById(id));
    }

    public JobPostResponseDTO addJob(JobPostRequestDTO request) {
        JobPost jobPost = mapper.toEntity(request);
        jobPost.setPostId(null);
        return mapper.toResponse(repo.save(jobPost));
    }

    public JobPostResponseDTO updateJob(int id, JobPostRequestDTO request) {
        JobPost existing = findById(id);
        existing.setPostProfile(request.postProfile());
        existing.setPostDesc(request.postDesc());
        existing.setReqExperience(request.reqExperience());
        existing.setPostTechStack(request.postTechStack());
        return mapper.toResponse(repo.save(existing));
    }

    public void deleteJob(int id) {
        if (!repo.existsById(id)) {
            throw new JobNotFoundException(id);
        }
        repo.deleteById(id);
    }

    private JobPost findById(int id) {
        return repo.findById(id).orElseThrow(() -> new JobNotFoundException(id));
    }
}
