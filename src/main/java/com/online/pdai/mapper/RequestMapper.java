package com.online.pdai.mapper;

import org.mapstruct.Mapper;

import com.online.pdai.dto.request.RoleRequest;
import com.online.pdai.dto.request.UserRequest;
import com.online.pdai.entity.Role;
import com.online.pdai.entity.User;

@Mapper(componentModel = "spring")
public interface RequestMapper {
    Role fromRequest(RoleRequest request);

    User fromRequest(UserRequest request);
}
