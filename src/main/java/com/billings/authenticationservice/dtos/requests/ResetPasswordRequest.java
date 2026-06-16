package com.billings.authenticationservice.dtos.requests;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class ResetPasswordRequest {
    private String token;
    private String newPassword;
}
