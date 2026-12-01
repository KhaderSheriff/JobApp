package com.agilesh.jobapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.service.JobService;


import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Controller 
public class JobController {

    @Autowired 
    private JobService jobService;

    @GetMapping({"/", "home"})
    public String home() {
        return "home";
    }
    
    @GetMapping("addjob")
    public String addJob(){
        return "addjob";
    }

    @PostMapping("handleForm")
    public String handleForm(JobPost jobPost) {
        jobService.addJob(jobPost);
        return "success";
    }

    @RequestMapping("viewalljobs")
    public String getAllJobs(Model m){
        List<JobPost> jobs = jobService.getAllJobs();
        m.addAttribute("jobPosts", jobs);
        return "viewalljobs";
    }
    
}
