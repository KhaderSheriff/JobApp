package com.agilesh.jobapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

@Service
public class JobService {

    private final JobRepo repo;

    public JobService(JobRepo repo) {
        this.repo = repo;
    }

    public List<JobPost> getAllJobs() {
        return repo.findAll();
    }

    public JobPost getJobById(int id) {
        return repo.findById(id).orElse(null);
    }

    public JobPost addJob(JobPost jobPost) {
        jobPost.setPostId(null);
        return repo.save(jobPost);
    }

    public JobPost updateJob(int id, JobPost jobPost) {
        JobPost existing = repo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setPostProfile(jobPost.getPostProfile());
        existing.setPostDesc(jobPost.getPostDesc());
        existing.setReqExperience(jobPost.getReqExperience());
        existing.setPostTechStack(jobPost.getPostTechStack());
        return repo.save(existing);
    }

    public boolean deleteJob(int id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
