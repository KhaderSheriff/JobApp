package com.agilesh.jobapp.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobPostRequestDTO {

    @NotBlank(message = "Post profile is required")
    private String postProfile;

    @NotBlank(message = "Post description is required")
    @Size(max = 1000, message = "Post description must be at most 1000 characters")
    private String postDesc;

    @Min(value = 0, message = "Experience must be 0 or more")
    private Integer reqExperience;

    @NotEmpty(message = "At least one tech stack is required")
    private List<String> postTechStack;
}
