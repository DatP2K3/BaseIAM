package com.online.pdai.dto.response;

import java.util.List;
import java.util.UUID;

import com.online.pdai.support.enums.EntityStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RoleDTO {
    UUID id;
    String name;
    String description;
    List<UUID> permissionId;
    boolean isRoot;
    boolean isDefault;
    EntityStatus status;
}
