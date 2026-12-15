package com.devconnect.DevConnect.dto.project;

import java.util.List;
import com.devconnect.DevConnect.model.ProjectStatus;
import java.time.LocalDateTime;

public record ProjectResponseDTO(
        Long id,
        String title,
        String description,
        ProjectStatus status,
        Long ownerId,
        List<Long> memberIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {}
