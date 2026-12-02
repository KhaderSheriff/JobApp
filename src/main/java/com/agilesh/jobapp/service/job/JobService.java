package com.agilesh.jobapp.service.job;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	@Transactional(readOnly = true)
	public List<JobPostResponseDTO> getAllJobs() {
		return mapper.toResponseList(repo.findAll());
	}

	@Transactional(readOnly = true)
	public JobPostResponseDTO getJobById(int id) {
		return mapper.toResponse(findJob(id));
	}

	@Transactional
	public JobPostResponseDTO addJob(JobPostRequestDTO request) {
		JobPost saved = repo.save(mapper.toEntity(request));
		return mapper.toResponse(saved);
	}

	@Transactional
	public JobPostResponseDTO updateJob(int id, JobPostRequestDTO request) {
		JobPost existing = findJob(id);
		mapper.apply(request, existing);
		return mapper.toResponse(repo.save(existing));
	}

	@Transactional
	public void deleteJob(int id) {
		repo.delete(findJob(id));
	}

	private JobPost findJob(int id) {
		return repo.findById(id).orElseThrow(() -> new JobNotFoundException(id));
	}
}
