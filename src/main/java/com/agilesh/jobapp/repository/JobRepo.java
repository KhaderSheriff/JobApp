package com.agilesh.jobapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.agilesh.jobapp.model.JobPost;

@Repository
public interface JobRepo extends JpaRepository<JobPost, Integer> {
}
