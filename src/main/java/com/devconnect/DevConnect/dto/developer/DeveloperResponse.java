package com.devconnect.DevConnect.dto.developer;

import java.util.List;
import java.time.LocalDateTime;

public record DeveloperResponse(Long developerId, String name, String email, String phoneNumber, String bio, String linkedInURL, String gitHubURL, List<Long> skillIds, LocalDateTime createdAt, LocalDateTime updatedAt) {}
