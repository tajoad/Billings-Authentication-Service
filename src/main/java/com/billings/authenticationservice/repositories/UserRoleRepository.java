package com.billings.authenticationservice.repositories;

import com.billings.authenticationservice.entities.Roles;
import com.billings.authenticationservice.entities.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {

}
