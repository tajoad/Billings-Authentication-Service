package com.billings.authenticationservice.services;

import com.billings.authenticationservice.dtos.requests.*;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;
import com.billings.authenticationservice.dtos.response.RolesResponseDto;
import com.billings.authenticationservice.entities.Permission;

import java.util.List;
import java.util.UUID;

public interface AuthService {

    void registerUser (SignupRequestDto signupRequestDto);

    ApiResponseDto<RolesResponseDto> registerRole (RolesRequestDto rolesRequestDto);

    ApiResponseDto<AuthResponseDto> authenticate(LoginRequestDto loginRequestDto);

    ApiResponseDto<?> initiatePasswordReset(String forgotPasswordRequest);
    ApiResponseDto<?> completePasswordReset(ResetPasswordRequest resetPasswordRequest);
    ApiResponseDto<Permission> createPermission(PermissionCreateRequest request);
    ApiResponseDto<List<Permission>> getAllPermissions();
    void assignPermissionToRole(UUID roleId, UUID permissionId);
    void revokePermissionFromRole(UUID roleId, UUID permissionId);

}
