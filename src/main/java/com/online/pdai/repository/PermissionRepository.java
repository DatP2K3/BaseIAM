package com.online.pdai.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.online.pdai.entity.Permission;
import com.online.pdai.support.enums.EntityStatus;

public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    List<Permission> findAllByIdInAndStatus(List<UUID> ids, EntityStatus status);
}
