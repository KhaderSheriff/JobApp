package com.agilesh.jobapp.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.exception.JobNotFoundException;
import com.agilesh.jobapp.service.job.JobService;

@SpringBootTest
class JobControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private JobService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllJobs_shouldReturnOk() throws Exception {
        when(service.getAllJobs()).thenReturn(List.of(
                new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, List.of("Java"))));

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].postProfile").value("Java Developer"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getJobById_shouldReturnNotFound() throws Exception {
        when(service.getJobById(99)).thenThrow(new JobNotFoundException(99));

        mockMvc.perform(get("/api/jobs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Job not found with id: 99"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void addJob_shouldReturnCreated() throws Exception {
        when(service.addJob(any(JobPostRequestDTO.class))).thenReturn(
                new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, List.of("Java")));

        String body = """
                {
                  "postProfile": "Java Developer",
                  "postDesc": "Backend role",
                  "reqExperience": 2,
                  "postTechStack": ["Java"]
                }
                """;

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.postProfile").value("Java Developer"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void addJob_withInvalidBody_shouldReturnBadRequest() throws Exception {
        String body = """
                {
                  "postProfile": "",
                  "postDesc": "",
                  "reqExperience": -1,
                  "postTechStack": []
                }
                """;

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.postProfile").value("Post profile is required"))
                .andExpect(jsonPath("$.fieldErrors.postTechStack").value("At least one tech stack is required"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void updateJob_shouldReturnNotFoundWhenMissing() throws Exception {
        when(service.updateJob(eq(99), any(JobPostRequestDTO.class)))
                .thenThrow(new JobNotFoundException(99));

        String body = """
                {
                  "postProfile": "Java Developer",
                  "postDesc": "Backend role",
                  "reqExperience": 2,
                  "postTechStack": ["Java"]
                }
                """;

        mockMvc.perform(put("/api/jobs/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteJob_shouldReturnNoContent() throws Exception {
        doNothing().when(service).deleteJob(1);

        mockMvc.perform(delete("/api/jobs/1"))
                .andExpect(status().isNoContent());
    }
}
