package com.online.pdai.dto.request;

import java.util.List;
import java.util.UUID;

import com.online.pdai.support.enums.EntityStatus;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleRequest {
    UUID id;
    String name;
    String description;
    List<UUID> permissionIds;
    boolean isRoot;
    boolean isDefault;
    EntityStatus status;
}
