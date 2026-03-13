package com.online.pdai.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.online.pdai.entity.RolePermission;
import com.online.pdai.support.enums.EntityStatus;

public interface RolePermissionRepository extends JpaRepository<RolePermission, UUID> {
    List<RolePermission> findByRoleId(UUID roleId);

    List<RolePermission> findByRoleIdAndStatus(UUID roleId, EntityStatus status);
}
