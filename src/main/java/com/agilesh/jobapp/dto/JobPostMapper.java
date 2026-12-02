package com.agilesh.jobapp.dto;

import java.util.List;

import org.springframework.stereotype.Component;

import com.agilesh.jobapp.model.JobPost;

@Component
public class JobPostMapper {

    public JobPost toEntity(JobPostRequestDTO request) {
        JobPost entity = new JobPost();
        entity.setPostProfile(request.getPostProfile());
        entity.setPostDesc(request.getPostDesc());
        entity.setReqExperience(request.getReqExperience());
        entity.setPostTechStack(request.getPostTechStack());
        return entity;
    }

    public void apply(JobPostRequestDTO request, JobPost entity) {
        entity.setPostProfile(request.getPostProfile());
        entity.setPostDesc(request.getPostDesc());
        entity.setReqExperience(request.getReqExperience());
        entity.setPostTechStack(request.getPostTechStack());
    }

    public JobPostResponseDTO toResponse(JobPost entity) {
        if (entity == null) {
            return null;
        }
        return new JobPostResponseDTO(
                entity.getPostId(),
                entity.getPostProfile(),
                entity.getPostDesc(),
                entity.getReqExperience(),
                entity.getPostTechStack());
    }

    public List<JobPostResponseDTO> toResponseList(List<JobPost> entities) {
        return entities.stream().map(this::toResponse).toList();
    }
}
