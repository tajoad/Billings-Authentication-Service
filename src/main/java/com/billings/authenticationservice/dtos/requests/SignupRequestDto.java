package com.billings.authenticationservice.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class SignupRequestDto {
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 32, message = "Password must be between 8 and 32 characters")
    private String password;

    @NotBlank(message = "User type is required")
    @Pattern(regexp = "^(BACKOFFICE|CUSTOMER)$", message = "User type must be either BACKOFFICE or CUSTOMER")
    private String userType;

    @NotBlank(message = "Role name is required")
    private String roleName;
}
