package com.billings.authenticationservice.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class PermissionCreateRequest {
    @NotBlank(message = "Permission name is required")
    private String name; // e.g., "user:write"

    private String description;
}
