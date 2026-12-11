package com.devconnect.DevConnect.dto.project;

import java.util.List;
import java.time.LocalDateTime;

public record ProjectResponse(Long projectId, String projectTitle, String description, Long ownerId, String githubUrl, List<Long> skillIds, LocalDateTime createdAt) {}
