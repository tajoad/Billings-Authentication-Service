package com.billings.authenticationservice.controllers;

import com.billings.authenticationservice.dtos.requests.LoginRequestDto;
import com.billings.authenticationservice.dtos.requests.SignupRequestDto;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;
import com.billings.authenticationservice.services.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Management", description = "Endpoints for user self-registration and cryptographic token verification.")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponseDto<Void>> signup(@Valid @RequestBody SignupRequestDto requestDto) {
        authService.registerUser(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("User registered successfully", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>>  login(@Valid @RequestBody LoginRequestDto requestDto) {
        AuthResponseDto authPayload = authService.authenticate(requestDto).getData();

        return ResponseEntity.ok(ApiResponseDto.success("Authentication successful", authPayload));
    }
}
