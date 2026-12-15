package com.devconnect.DevConnect.dto.developer;

import java.util.List;
import java.time.LocalDateTime;

public record DeveloperResponseDTO(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        Double yearsOfExperience,
        String city,
        String gitHubUrl,
        String linkedInUrl,
        List<Long> skillIds,
        List<String> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {}
