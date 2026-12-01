package com.agilesh.jobapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

@Service 
public class JobService {

    @Autowired 
    private JobRepo jobRepo;

    public void addJob(JobPost jobPost){
        jobRepo.addJob(jobPost);
    }

    public List<JobPost> getAllJobs(){
        return jobRepo.getAllJobs();
    }

}
