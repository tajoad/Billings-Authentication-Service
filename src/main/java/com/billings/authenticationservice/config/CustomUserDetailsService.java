package com.billings.authenticationservice.config;

import com.billings.authenticationservice.entities.Users;
import com.billings.authenticationservice.repositories.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service("userDetailsService")
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        if (user.getRoles() != null) {
            user.getRoles().forEach(userRole -> {
                if (userRole.getRole() != null) {
                    // Force load the role name
                    userRole.getRole().getName();

                    if (userRole.getRole().getPermissions() != null) {
                        // Force Hibernate to query and populate the Set size
                        userRole.getRole().getPermissions().size();
                    }
                }
            });
        }
        return new CustomUserDetails(user);
    }
}
