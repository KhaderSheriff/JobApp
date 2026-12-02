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
import org.mockito.Spy;

import com.agilesh.jobapp.dto.JobPostMapper;
import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

class JobServiceTest {

    @Mock
    private JobRepo repo;

    @Spy
    private JobPostMapper mapper = new JobPostMapper();

    @InjectMocks
    private JobService service;

    private JobPost sampleJob;
    private JobPostRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleJob = new JobPost(1, "Java Developer", "Backend role", 2, Arrays.asList("Java", "Spring Boot"));
        sampleRequest = new JobPostRequestDTO("Java Developer", "Backend role", 2, Arrays.asList("Java"));
    }

    @Test
    void getAllJobs_shouldReturnJobs() {
        when(repo.findAll()).thenReturn(List.of(sampleJob));

        List<JobPostResponseDTO> jobs = service.getAllJobs();

        assertEquals(1, jobs.size());
        assertEquals("Java Developer", jobs.get(0).getPostProfile());
        assertEquals(1, jobs.get(0).getPostId());
    }

    @Test
    void addJob_shouldSaveJob() {
        when(repo.save(any(JobPost.class))).thenReturn(sampleJob);

        JobPostResponseDTO saved = service.addJob(sampleRequest);

        assertNotNull(saved);
        assertEquals("Java Developer", saved.getPostProfile());
        verify(repo, times(1)).save(any(JobPost.class));
    }

    @Test
    void updateJob_shouldReturnNullWhenMissing() {
        when(repo.findById(99)).thenReturn(Optional.empty());

        JobPostResponseDTO updated = service.updateJob(99, sampleRequest);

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
