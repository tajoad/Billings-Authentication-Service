package com.billings.authenticationservice.services.implementation;

import com.billings.authenticationservice.config.JwtProvider;
import com.billings.authenticationservice.dtos.requests.LoginRequestDto;
import com.billings.authenticationservice.dtos.requests.SignupRequestDto;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;
import com.billings.authenticationservice.entities.Roles;
import com.billings.authenticationservice.entities.UserRole;
import com.billings.authenticationservice.entities.Users;
import com.billings.authenticationservice.repositories.RolesRepository;
import com.billings.authenticationservice.repositories.UserRoleRepository;
import com.billings.authenticationservice.repositories.UsersRepository;
import com.billings.authenticationservice.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final UsersRepository usersRepository;
    private final RolesRepository rolesRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public void registerUser(SignupRequestDto signupRequestDto) {
        if (usersRepository.existsByEmail(signupRequestDto.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        Users users = Users.builder()
                .email(signupRequestDto.getEmail())
                .passwordHash(passwordEncoder.encode(signupRequestDto.getPassword()))
                .userType(signupRequestDto.getUserType())
                .isActive(true)
                .build();
        // Assign corresponding system roles based on application signup context
        Users savedUser = usersRepository.save(users);

        Roles targetRole = rolesRepository.findByName(signupRequestDto.getRoleName())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        UserRole userRole = UserRole.builder()
                .user(savedUser)
                .role(targetRole)
                .build();

        userRoleRepository.save(userRole);

    }

    @Override
    public ApiResponseDto<AuthResponseDto> authenticate(LoginRequestDto loginRequestDto) {
        Users user = usersRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new IllegalStateException("This account has been deactivated");
        }

        // Verify cleartext password matches encrypted database hash
        if (!passwordEncoder.matches(loginRequestDto.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Convert domain roles into Spring Security authorities mapping
        Set<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(userRole -> new SimpleGrantedAuthority(userRole.getRole().getName()))
                .collect(Collectors.toSet());

        UserDetails userDetails = new User(user.getEmail(), user.getPasswordHash(), authorities);

        // Generate the token payload with custom claims embedded
        String token = jwtProvider.generateToken(userDetails, user.getUserType(), user.getId().toString());

        AuthResponseDto authResponseData = new AuthResponseDto(
                token,
                "Bearer",
                user.getUserType(),
                user.getId().toString()
        );

        // 2. Wrap it inside your unified corporate envelope structure
        return ApiResponseDto.success("Authentication successful", authResponseData);
    }
}
