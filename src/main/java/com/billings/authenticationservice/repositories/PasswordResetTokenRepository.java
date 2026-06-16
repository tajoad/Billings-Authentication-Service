package com.billings.authenticationservice.repositories;

import com.billings.authenticationservice.entities.PasswordResetToken;
import com.billings.authenticationservice.entities.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByToken (String name);
}
