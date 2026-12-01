package com.agilesh.jobapp.repository;

import java.util.*;

import org.springframework.stereotype.Repository;

import com.agilesh.jobapp.model.JobPost;

@Repository 
public class JobRepo {

    List<JobPost> jobs = new ArrayList<>(Arrays.asList(
        new JobPost(1, "Java Developer",
            "Design and build scalable backend services using Spring Boot.",
            2, Arrays.asList("Java", "Spring Boot", "MySQL", "REST")),

        new JobPost(2, "Frontend Developer",
            "Build responsive web interfaces with React and modern JavaScript.",
            3, Arrays.asList("JavaScript", "React", "HTML5", "CSS3")),

        new JobPost(3, "Full Stack Developer",
            "Develop end-to-end features across React frontend and Node.js backend.",
            4, Arrays.asList("Java", "React", "Node.js", "MongoDB")),

        new JobPost(4, "DevOps Engineer",
            "Automate CI/CD pipelines and manage cloud infrastructure.",
            5, Arrays.asList("Docker", "Kubernetes", "Jenkins", "AWS")),

        new JobPost(5, "Data Scientist",
            "Analyze data and build machine learning models for business insights.",
            3, Arrays.asList("Python", "Machine Learning", "TensorFlow", "SQL"))
    ));

    public List<JobPost> getAllJobs(){
        return jobs;
    }

    public void addJob(JobPost job){
        jobs.add(job);
    }
}
