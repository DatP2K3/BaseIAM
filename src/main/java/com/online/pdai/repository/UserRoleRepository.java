package com.online.pdai.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.online.pdai.entity.UserRole;
import com.online.pdai.support.enums.EntityStatus;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    Optional<UserRole> findByUserIdAndStatus(UUID userId, EntityStatus status);

    List<UserRole> findAllByRoleIdAndStatus(UUID roleId, EntityStatus status);
}
