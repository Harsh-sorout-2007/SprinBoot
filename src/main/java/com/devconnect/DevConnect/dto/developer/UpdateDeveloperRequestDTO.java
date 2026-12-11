package com.devconnect.DevConnect.dto.developer;

import java.util.List;

public record UpdateDeveloperRequestDTO(String name, String email, String phoneNumber, String bio, String githubUrl, String linkedInUrl, List<Long> skillIds) {}
