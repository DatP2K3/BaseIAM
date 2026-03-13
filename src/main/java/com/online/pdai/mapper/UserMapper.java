package com.online.pdai.mapper;

import org.mapstruct.Mapper;

import com.online.pdai.dto.response.UserDTO;
import com.online.pdai.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper extends BaseMapper<UserDTO, User> {}
