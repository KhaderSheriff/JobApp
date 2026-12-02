package com.agilesh.jobapp.exception;

public class JobNotFoundException extends RuntimeException {

    public JobNotFoundException(int id) {
        super("Job not found with id: " + id);
    }
}
