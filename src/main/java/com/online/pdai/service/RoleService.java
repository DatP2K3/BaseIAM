package com.online.pdai.service;

import java.util.UUID;

import com.online.pdai.dto.request.RoleRequest;
import com.online.pdai.dto.response.RoleDTO;

public interface RoleService {
    RoleDTO create(RoleRequest request);

    RoleDTO update(RoleRequest request);

    void lock(UUID roleId);

    void unLock(UUID roleId);
}
