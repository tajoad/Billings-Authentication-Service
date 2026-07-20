package com.billings.authenticationservice.controllers;

import com.billings.authenticationservice.dtos.requests.*;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;
import com.billings.authenticationservice.dtos.response.RolesResponseDto;
import com.billings.authenticationservice.entities.Permission;
import com.billings.authenticationservice.services.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth/")
@RequiredArgsConstructor
@Tag(name = "Authentication Management", description = "Endpoints for user self-registration and cryptographic token verification.")
public class AuthController {

    private final AuthService authService;


   // @PreAuthorize("hasAuthority('create')")
    @PostMapping("signup")
    public ResponseEntity<ApiResponseDto<Void>> signup(@Valid @RequestBody SignupRequestDto requestDto) {
        authService.registerUser(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("User registered successfully", null));
    }

    @PostMapping("login")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>>  login(@Valid @RequestBody LoginRequestDto requestDto) {
        System.out.println("LOGIN METHOD CALLED");
        AuthResponseDto authPayload = authService.authenticate(requestDto).getData();

        return ResponseEntity.ok(ApiResponseDto.success("Authentication successful", authPayload));
    }

    @PostMapping("create-role")
    public ResponseEntity<RolesResponseDto> createRole(@Valid @RequestBody RolesRequestDto rolesRequestDto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.registerRole(rolesRequestDto).getData());
    }

    @PostMapping("forgot-password")
    public ResponseEntity<ApiResponseDto<?>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.initiatePasswordReset(request.getEmail()));
    }

    @PostMapping("reset-password")
    public ResponseEntity<ApiResponseDto<?>> resetPassword(@RequestBody ResetPasswordRequest resetPasswordRequest) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.completePasswordReset(resetPasswordRequest));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("permissions")
    public ResponseEntity<ApiResponseDto<Permission>> createPermission(@Valid @RequestBody PermissionCreateRequest request) {
        return ResponseEntity.ok(authService.createPermission(request));
    }

    // 2. Fetch all system permissions
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("permissions")
    public ResponseEntity<ApiResponseDto<List<Permission>>> getAllPermissions() {
        return ResponseEntity.ok(authService.getAllPermissions());
    }

    // 3. Link a permission to a specific role
    @PostMapping("assign")
    public ResponseEntity <ApiResponseDto<String>> assignPermissionToRole(@Valid @RequestBody RolePermissionAssignRequest request) {
        authService.assignPermissionToRole(request.getRoleId(), request.getPermissionId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Permission assigned successfully to role.", null));
    }

    // 4. Unlink a permission from a specific role
    @DeleteMapping("revoke")
    public ResponseEntity<ApiResponseDto<String>> revokePermissionFromRole(@Valid @RequestBody RolePermissionAssignRequest request) {
        authService.revokePermissionFromRole(request.getRoleId(), request.getPermissionId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Permission successfully revoked from role.", null));
    }
}
