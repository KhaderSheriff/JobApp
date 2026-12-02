package com.agilesh.jobapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agilesh.jobapp.model.JobPost;

public interface JobRepo extends JpaRepository<JobPost, Integer> {
}
