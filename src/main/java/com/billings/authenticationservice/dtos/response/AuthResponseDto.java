package com.billings.authenticationservice.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
public class AuthResponseDto {
    private String accessToken;
    private String tokenType; // Will return "Bearer"
    private String userType;
    private String accountId;
}
