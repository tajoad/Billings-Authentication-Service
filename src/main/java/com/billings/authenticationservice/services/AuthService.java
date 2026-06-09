package com.billings.authenticationservice.services;

import com.billings.authenticationservice.dtos.requests.LoginRequestDto;
import com.billings.authenticationservice.dtos.requests.SignupRequestDto;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;

public interface AuthService {

    void registerUser (SignupRequestDto signupRequestDto);

    ApiResponseDto<AuthResponseDto> authenticate(LoginRequestDto loginRequestDto);
}
