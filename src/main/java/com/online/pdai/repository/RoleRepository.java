package com.online.pdai.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.online.pdai.entity.Role;
import com.online.pdai.support.enums.EntityStatus;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Boolean existsByName(String name);

    Optional<Role> findByIdAndStatus(UUID id, EntityStatus status);

    Optional<Role> findByNameAndStatus(String name, EntityStatus status);
}
