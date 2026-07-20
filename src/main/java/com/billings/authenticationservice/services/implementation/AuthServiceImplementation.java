package com.billings.authenticationservice.services.implementation;

import com.billings.authenticationservice.config.JwtProvider;
import com.billings.authenticationservice.dtos.requests.*;
import com.billings.authenticationservice.dtos.response.ApiResponseDto;
import com.billings.authenticationservice.dtos.response.AuthResponseDto;
import com.billings.authenticationservice.dtos.response.RolesResponseDto;
import com.billings.authenticationservice.entities.*;
import com.billings.authenticationservice.exceptions.AccountDeactivatedException;
import com.billings.authenticationservice.exceptions.AuthenticationFailedException;
import com.billings.authenticationservice.exceptions.InvalidTokenException;
import com.billings.authenticationservice.exceptions.TokenExpiredException;
import com.billings.authenticationservice.repositories.*;
import com.billings.authenticationservice.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final UsersRepository usersRepository;
    private final RolesRepository rolesRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PermissionRepository permissionRepository;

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
        System.out.println(targetRole);
        UserRole userRole = UserRole.builder()
                .user(savedUser)
                .role(targetRole)
                .build();

        userRoleRepository.save(userRole);

    }

    @Override
    public ApiResponseDto<RolesResponseDto> registerRole(RolesRequestDto rolesRequestDto) {
        if (rolesRepository.existsByName(rolesRequestDto.getName())) {
            throw new IllegalArgumentException("Role with name " + rolesRequestDto.getName() + " already exists");
        }
        Roles role = Roles.builder().name(rolesRequestDto.getName()).build();
        Roles savedRole = rolesRepository.save(role);
        return ApiResponseDto.success("User registered successfully", mapToDto(savedRole));
    }

    private RolesResponseDto mapToDto (Roles savedRole) {
        RolesResponseDto dto = new RolesResponseDto();
        dto.setId(savedRole.getId());
        dto.setName(savedRole.getName());
        return dto;
    }

    @Override
    public ApiResponseDto<AuthResponseDto> authenticate(LoginRequestDto loginRequestDto) {
        Users user = usersRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));

        if (!user.isActive()) {
            throw new AccountDeactivatedException("This account has been deactivated");
        }

        // Verify cleartext password matches encrypted database hash
        if (!passwordEncoder.matches(loginRequestDto.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid email or password");
        }

        Set<SimpleGrantedAuthority> authorities = new java.util.HashSet<>();

        if (user.getRoles() != null) {
            user.getRoles().forEach(userRole -> {
                if (userRole.getRole() != null) {
                    // 1. Add the Role itself
                    authorities.add(new SimpleGrantedAuthority(userRole.getRole().getName()));

                    // 2. Fetch and add the individual permissions linked to this role
                    if (userRole.getRole().getPermissions() != null) {
                        userRole.getRole().getPermissions().forEach(permission -> {
                            authorities.add(new SimpleGrantedAuthority(permission.getName()));
                        });
                    }
                }
            });
        }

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

    @Override
    public ApiResponseDto<?> initiatePasswordReset(String forgotPasswordRequest) {
        Optional<Users> userOpt = usersRepository.findByEmail(forgotPasswordRequest);

        if (userOpt.isPresent()) {
            Users user = userOpt.get();

            // 1. Generate token
            String token = UUID.randomUUID().toString();

            // 2. Set strict expiration (900 seconds = 15 minutes)
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .token(token)
                    .user(user)
                    .expiryDate(Instant.now().plusSeconds(900))
                    .build();

            passwordResetTokenRepository.save(resetToken);

            // 3. Trigger email send (Ideally in a background thread/event listener)
            //emailService.sendResetEmail(user.getEmail(), token);
        }
        return ApiResponseDto.success("If your email matches an account in our system, a reset link has been sent. Thank you", null);
    }

    @Override
    public ApiResponseDto<?> completePasswordReset(ResetPasswordRequest resetPasswordRequest) {
        // 1. Find and validate the token
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(resetPasswordRequest.getToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid or non-existent reset token."));

        // 2. Enforce the time limit
        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("The reset link has expired. Please request a new one.");
        }

        // 3. Extract the parent entity
        Users user = resetToken.getUser();

        // 4. Crypto processing: Securely hash the plain-text password
        String encryptedPassword = passwordEncoder.encode(resetPasswordRequest.getNewPassword());
        user.setPasswordHash(encryptedPassword);
        usersRepository.save(user); // Password updated successfully!

        // 5. Burn the token so it can never be used again
        passwordResetTokenRepository.delete(resetToken);

        // 6. Security Wipe: Invalidate their active refresh tokens across devices
        //refreshTokenRepository.revokeAllByUserId(user.getId());

       return ApiResponseDto.success("Password reset completed.", null);
    }

    @Override
    public ApiResponseDto<Permission>  createPermission(PermissionCreateRequest request) {
        if (permissionRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Permission already exists");
        }
        Permission permission = Permission.builder()
                .name(request.getName().toLowerCase().trim())
                .description(request.getDescription())
                .build();
         permissionRepository.save(permission);
        return ApiResponseDto.success("Permission Successfully Created.", null);
    }

    @Override
    public ApiResponseDto<List<Permission>> getAllPermissions() {
        return ApiResponseDto.success("Permission Successfully fetched.", permissionRepository.findAll());
    }

    @Override
    public void assignPermissionToRole(UUID roleId, UUID permissionId) {
        Roles role = rolesRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        role.getPermissions().add(permission); // Hibernate updates join table automatically
        rolesRepository.save(role);
    }

    @Override
    public void revokePermissionFromRole(UUID roleId, UUID permissionId) {
        Roles role = rolesRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        role.getPermissions().remove(permission);
        rolesRepository.save(role);
    }
}
