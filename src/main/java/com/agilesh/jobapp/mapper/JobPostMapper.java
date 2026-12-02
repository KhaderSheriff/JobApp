package com.agilesh.jobapp.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.model.JobPost;

@Component
public class JobPostMapper {

	public JobPost toEntity(JobPostRequestDTO request) {
		JobPost job = new JobPost();
		apply(request, job);
		return job;
	}

	public void apply(JobPostRequestDTO request, JobPost job) {
		job.setPostProfile(request.postProfile());
		job.setPostDesc(request.postDesc());
		job.setReqExperience(request.reqExperience());
		job.setPostTechStack(request.postTechStack());
	}

	public JobPostResponseDTO toResponse(JobPost job) {
		return new JobPostResponseDTO(
				job.getPostId(),
				job.getPostProfile(),
				job.getPostDesc(),
				job.getReqExperience(),
				job.getPostTechStack());
	}

	public List<JobPostResponseDTO> toResponseList(List<JobPost> jobs) {
		return jobs.stream().map(this::toResponse).toList();
	}
}
