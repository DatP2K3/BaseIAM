package com.online.pdai.dto.request;

import java.util.UUID;

import com.online.pdai.support.enums.EntityStatus;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRequest {
    UUID id;
    String fullName;
    String userName;
    String phoneNumber;
    String email;
    String password;
    EntityStatus status;
}
