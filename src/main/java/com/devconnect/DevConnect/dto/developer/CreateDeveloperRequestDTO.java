package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

public record CreateDeveloperRequestDTO(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 16) @Pattern(regexp = "^\\+[1-9]\\d{6,14}$") String phoneNumber,
        @NotBlank @Size(max = 255) String bio,
        @URL String githubUrl,
        @URL String linkedInUrl,
        List<Long> skillIds) {}
