package com.agilesh.jobapp.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.model.JobPost;

@Component
public class JobPostMapper {

    public JobPost toEntity(JobPostRequestDTO request) {
        JobPost jobPost = new JobPost();
        jobPost.setPostProfile(request.postProfile());
        jobPost.setPostDesc(request.postDesc());
        jobPost.setReqExperience(request.reqExperience());
        jobPost.setPostTechStack(request.postTechStack());
        return jobPost;
    }

    public JobPostResponseDTO toResponse(JobPost jobPost) {
        return new JobPostResponseDTO(
                jobPost.getPostId(),
                jobPost.getPostProfile(),
                jobPost.getPostDesc(),
                jobPost.getReqExperience(),
                jobPost.getPostTechStack());
    }

    public List<JobPostResponseDTO> toResponseList(List<JobPost> jobPosts) {
        return jobPosts.stream().map(this::toResponse).toList();
    }
}
