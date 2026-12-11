package com.devconnect.DevConnect.dto.project;

import java.util.List;

public record UpdateProjectRequestDTO(String projectTitle, String description, Long ownerId, String githubUrl, List<Long> skillIds) {}
