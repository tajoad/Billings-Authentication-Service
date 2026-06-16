package com.billings.authenticationservice.dtos.requests;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
@RequiredArgsConstructor
public class RolePermissionAssignRequest {
    @NotNull(message = "Role ID is required")
    private UUID roleId;

    @NotNull(message = "Permission ID is required")
    private UUID permissionId;
}
