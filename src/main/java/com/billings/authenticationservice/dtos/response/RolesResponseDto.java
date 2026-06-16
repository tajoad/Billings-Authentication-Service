package com.billings.authenticationservice.dtos.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
@RequiredArgsConstructor
public class RolesResponseDto {
    private UUID id;

    @NotBlank(message = "Role name is required")
    @Schema(
            description = "The authority name assigned to the role, prefixed with ROLE_",
            example = "ROLE_CUSTOMER",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;
}
