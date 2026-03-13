package com.online.pdai.dto.response;

import java.util.UUID;

import com.online.pdai.support.enums.EntityStatus;
import com.online.pdai.support.enums.Scope;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PermissionDTO {
    UUID id;
    String resourceCode;
    Scope scope;
    String name;
    String groupPermissionId;
    EntityStatus status;
}
