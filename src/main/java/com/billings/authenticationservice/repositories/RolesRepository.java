package com.billings.authenticationservice.repositories;

import com.billings.authenticationservice.entities.Roles;
import com.billings.authenticationservice.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RolesRepository extends JpaRepository<Roles, UUID> {
    Optional<Roles> findByName (String name);
    boolean existsByName(String name);
}
