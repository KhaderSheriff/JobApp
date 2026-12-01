package com.agilesh.jobapp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

class JobServiceTest {

    @Mock
    private JobRepo repo;

    @InjectMocks
    private JobService service;

    private JobPost sampleJob;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleJob = new JobPost(1, "Java Developer", "Backend role", 2, Arrays.asList("Java", "Spring Boot"));
    }

    @Test
    void getAllJobs_shouldReturnJobs() {
        when(repo.findAll()).thenReturn(List.of(sampleJob));

        List<JobPost> jobs = service.getAllJobs();

        assertEquals(1, jobs.size());
        assertEquals("Java Developer", jobs.get(0).getPostProfile());
    }

    @Test
    void addJob_shouldSaveJob() {
        when(repo.save(any(JobPost.class))).thenReturn(sampleJob);

        JobPost saved = service.addJob(new JobPost(0, "Java Developer", "Backend role", 2, Arrays.asList("Java")));

        assertNotNull(saved);
        verify(repo, times(1)).save(any(JobPost.class));
    }

    @Test
    void updateJob_shouldReturnNullWhenMissing() {
        when(repo.findById(99)).thenReturn(Optional.empty());

        JobPost updated = service.updateJob(99, sampleJob);

        assertNull(updated);
        verify(repo, never()).save(any(JobPost.class));
    }

    @Test
    void deleteJob_shouldReturnFalseWhenMissing() {
        when(repo.existsById(99)).thenReturn(false);

        boolean deleted = service.deleteJob(99);

        assertFalse(deleted);
        verify(repo, never()).deleteById(99);
    }
}