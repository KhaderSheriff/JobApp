package com.agilesh.jobapp.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobPostResponseDTO {

    private Integer postId;

    private String postProfile;

    private String postDesc;

    private Integer reqExperience;

    private List<String> postTechStack;
}
