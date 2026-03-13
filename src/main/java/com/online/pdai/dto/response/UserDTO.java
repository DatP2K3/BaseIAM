package com.online.pdai.dto.response;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.online.pdai.support.enums.EntityStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserDTO extends AuditDTO {
    UUID id;
    String fullName;
    String userName;
    String phoneNumber;
    String email;

    @JsonIgnore
    String password;

    EntityStatus status;
}
