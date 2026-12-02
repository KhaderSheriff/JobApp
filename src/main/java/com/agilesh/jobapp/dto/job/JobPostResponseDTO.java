package com.agilesh.jobapp.dto.job;

import java.util.List;

public record JobPostResponseDTO(
        Integer postId,
        String postProfile,
        String postDesc,
        Integer reqExperience,
        List<String> postTechStack) {
}
