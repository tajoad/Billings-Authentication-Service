package com.billings.authenticationservice.config;

import com.billings.authenticationservice.entities.Permission;
import com.billings.authenticationservice.entities.UserRole;
import com.billings.authenticationservice.entities.Users;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Getter
public class CustomUserDetails implements UserDetails {

    private final Users user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // Ensure this matches the field name in your Users entity (userRoles vs roles)
        if (user.getRoles() != null) {
            for (UserRole userRole : user.getRoles()) {

                // 1. Add the High-Level Role (e.g., "ROLE_ADMIN")
                if (userRole.getRole() != null && userRole.getRole().getName() != null) {
                    authorities.add(new SimpleGrantedAuthority(userRole.getRole().getName()));

                    // 2. Add Fine-Grained Permissions (e.g., "terminal:create")
                    if (userRole.getRole().getPermissions() != null) {
                        for (Permission permission : userRole.getRole().getPermissions()) {
                            authorities.add(new SimpleGrantedAuthority(permission.getName()));
                        }
                    }
                }
            }
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash(); // Maps to your encrypted database string
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // Maps your login identifier (email) to Spring's username track
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}