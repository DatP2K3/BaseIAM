package com.online.pdai.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.online.pdai.dto.request.RoleRequest;
import com.online.pdai.dto.response.RoleDTO;
import com.online.pdai.entity.Permission;
import com.online.pdai.entity.Role;
import com.online.pdai.entity.RolePermission;
import com.online.pdai.entity.User;
import com.online.pdai.entity.UserRole;
import com.online.pdai.exception.PDAIError;
import com.online.pdai.exception.PDAIException;
import com.online.pdai.mapper.RequestMapper;
import com.online.pdai.mapper.RoleMapper;
import com.online.pdai.repository.PermissionRepository;
import com.online.pdai.repository.RolePermissionRepository;
import com.online.pdai.repository.RoleRepository;
import com.online.pdai.repository.UserRepository;
import com.online.pdai.repository.UserRoleRepository;
import com.online.pdai.service.RoleService;
import com.online.pdai.support.enums.EntityStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final RequestMapper requestMapper;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    @Override
    public RoleDTO create(RoleRequest request) {
        Role oldRole = this.roleRepository
                .findByNameAndStatus(request.getName(), EntityStatus.ACTIVE)
                .orElse(null);
        if (oldRole != null) {
            throw new PDAIException(PDAIError.ROLE_IS_ALREADY_EXIST);
        }

        Role newRole = this.requestMapper.fromRequest(request);
        RoleDTO roleDTO = this.roleMapper.toDto(this.roleRepository.save(newRole));

        List<Permission> permissions =
                this.permissionRepository.findAllByIdInAndStatus(request.getPermissionIds(), EntityStatus.ACTIVE);
        List<UUID> permissionIds = permissions.stream().map(Permission::getId).toList();
        roleDTO.setPermissionId(permissionIds);

        List<RolePermission> rolePermissions = new ArrayList<>();
        permissionIds.forEach(permissionId -> {
            RolePermission rolePermission = RolePermission.builder()
                    .roleId(roleDTO.getId())
                    .permissionId(permissionId)
                    .status(EntityStatus.ACTIVE)
                    .build();

            rolePermissions.add(rolePermission);
        });
        this.rolePermissionRepository.saveAll(rolePermissions);

        return roleDTO;
    }

    @Override
    public RoleDTO update(RoleRequest request) {
        Role role = this.roleRepository
                .findByNameAndStatus(request.getName(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.ROLE_NOT_EXISTED));

        List<RolePermission> rolePermissions =
                this.rolePermissionRepository.findByRoleIdAndStatus(role.getId(), EntityStatus.ACTIVE);
        Map<UUID, RolePermission> rolePermissionMap = rolePermissions.stream()
                .peek(rp -> rp.setStatus(EntityStatus.INACTIVE))
                .collect(Collectors.toMap(RolePermission::getPermissionId, Function.identity()));

        request.getPermissionIds().forEach(permissionId -> {
            if (rolePermissionMap.containsKey(permissionId)) {
                rolePermissionMap.get(permissionId).setStatus(EntityStatus.ACTIVE);
            } else {
                RolePermission newRolePermission = RolePermission.builder()
                        .roleId(role.getId())
                        .permissionId(permissionId)
                        .status(EntityStatus.ACTIVE)
                        .build();

                rolePermissions.add(newRolePermission);
            }
        });

        this.rolePermissionRepository.saveAll(rolePermissions);

        role.setStatus(request.getStatus());
        role.setRoot(request.isRoot());
        role.setDefault(request.isDefault());
        List<UUID> permissionIds =
                rolePermissions.stream().map(RolePermission::getPermissionId).toList();
        RoleDTO roleDTO = this.roleMapper.toDto(this.roleRepository.save(role));
        roleDTO.setPermissionId(permissionIds);
        return roleDTO;
    }

    @Override
    public void lock(UUID roleId) {
        Role role = this.roleRepository
                .findByIdAndStatus(roleId, EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.ROLE_NOT_EXISTED));
        this.validateRole(roleId);
        role.setStatus(EntityStatus.INACTIVE);
        this.roleRepository.save(role);
    }

    @Override
    public void unLock(UUID roleId) {
        Role role = this.roleRepository
                .findByIdAndStatus(roleId, EntityStatus.INACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.ROLE_NOT_EXISTED));

        role.setStatus(EntityStatus.ACTIVE);
        this.roleRepository.save(role);
    }

    private void validateRole(UUID roleId) {
        List<UserRole> userRoles = this.userRoleRepository.findAllByRoleIdAndStatus(roleId, EntityStatus.INACTIVE);

        List<UUID> userIds = userRoles.stream().map(UserRole::getUserId).toList();

        List<User> users = this.userRepository.findAllByIdInAndStatus(userIds, EntityStatus.ACTIVE);

        if (!users.isEmpty()) {
            throw new PDAIException(PDAIError.ROLE_NOT_EXISTED);
        }
    }
}
