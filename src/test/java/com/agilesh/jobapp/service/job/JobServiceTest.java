package com.agilesh.jobapp.service.job;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.exception.JobNotFoundException;
import com.agilesh.jobapp.mapper.JobPostMapper;
import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepo repo;

    private JobService service;

    @BeforeEach
    void setup() {
        service = new JobService(repo, new JobPostMapper());
    }

    @Test
    void getAllJobs_shouldMapEntitiesToResponses() {
        when(repo.findAll()).thenReturn(List.of(jobPost(1, "Java Developer")));

        List<JobPostResponseDTO> result = service.getAllJobs();

        assertEquals(1, result.size());
        assertEquals("Java Developer", result.get(0).postProfile());
    }

    @Test
    void addJob_shouldIgnoreIdAndSave() {
        JobPostRequestDTO request = new JobPostRequestDTO(
                "Java Developer", "Backend role", 2, List.of("Java"));
        when(repo.save(any(JobPost.class))).thenAnswer(invocation -> {
            JobPost job = invocation.getArgument(0);
            job.setPostId(10);
            return job;
        });

        JobPostResponseDTO result = service.addJob(request);

        assertEquals(10, result.postId());
        assertEquals("Java Developer", result.postProfile());
        verify(repo).save(any(JobPost.class));
    }

    @Test
    void updateJob_shouldCopyFieldsAndSave() {
        JobPost existing = jobPost(1, "Old Profile");
        when(repo.findById(1)).thenReturn(Optional.of(existing));
        when(repo.save(existing)).thenReturn(existing);

        JobPostResponseDTO result = service.updateJob(1,
                new JobPostRequestDTO("New Profile", "New desc", 5, List.of("Java", "Spring")));

        assertEquals("New Profile", result.postProfile());
        assertEquals("New desc", result.postDesc());
        assertEquals(5, result.reqExperience());
        assertEquals(List.of("Java", "Spring"), result.postTechStack());
    }

    @Test
    void updateJob_whenMissing_shouldThrow() {
        when(repo.findById(99)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class,
                () -> service.updateJob(99, new JobPostRequestDTO("X", "Y", 1, List.of("Java"))));
    }

    @Test
    void deleteJob_whenMissing_shouldThrow() {
        when(repo.existsById(99)).thenReturn(false);

        assertThrows(JobNotFoundException.class, () -> service.deleteJob(99));
    }

    @Test
    void addJob_shouldNotSetIdFromRequest() {
        JobPostRequestDTO request = new JobPostRequestDTO(
                "Java Developer", "Backend role", 2, List.of("Java"));
        when(repo.save(any(JobPost.class))).thenAnswer(invocation -> {
            JobPost job = invocation.getArgument(0);
            assertNull(job.getPostId());
            job.setPostId(11);
            return job;
        });

        service.addJob(request);
    }

    private JobPost jobPost(int id, String profile) {
        return new JobPost(id, profile, "Backend role", 2, List.of("Java"));
    }
}
