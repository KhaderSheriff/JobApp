package com.agilesh.jobapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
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

import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.service.JobService;

@SpringBootTest
class JobControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private JobService service;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllJobs_shouldReturnOk() throws Exception {
        List<JobPostResponseDTO> jobs = List.of(
                new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, Arrays.asList("Java")));
        when(service.getAllJobs()).thenReturn(jobs);

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].postProfile").value("Java Developer"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void addJob_shouldReturnCreated() throws Exception {
        JobPostResponseDTO saved = new JobPostResponseDTO(1, "Java Developer", "Backend role", 2,
                Arrays.asList("Java"));
        when(service.addJob(any(JobPostRequestDTO.class))).thenReturn(saved);

        String body = """
                {
                  "postProfile": "Java Developer",
                  "postDesc": "Backend role",
                  "reqExperience": 2,
                  "postTechStack": ["Java"]
                }
                """;

        mockMvc.perform(post("/api/jobs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postProfile").value("Java Developer"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void updateJob_shouldReturnNotFoundWhenMissing() throws Exception {
        when(service.updateJob(eq(99), any(JobPostRequestDTO.class))).thenReturn(null);

        String body = """
                {
                  "postProfile": "Java Developer",
                  "postDesc": "Backend role",
                  "reqExperience": 2,
                  "postTechStack": ["Java"]
                }
                """;

        mockMvc.perform(put("/api/jobs/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void addJob_shouldReturnBadRequestWhenInvalid() throws Exception {
        String body = """
                {
                  "postProfile": "",
                  "postDesc": "",
                  "reqExperience": -1,
                  "postTechStack": []
                }
                """;

        mockMvc.perform(post("/api/jobs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.postProfile").exists());
    }
}
