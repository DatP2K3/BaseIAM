package com.online.pdai.mapper;

import org.mapstruct.Mapper;

import com.online.pdai.dto.response.RoleDTO;
import com.online.pdai.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper extends BaseMapper<RoleDTO, Role> {}
