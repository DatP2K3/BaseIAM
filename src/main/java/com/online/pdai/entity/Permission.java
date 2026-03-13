package com.online.pdai.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.online.pdai.support.enums.EntityStatus;
import com.online.pdai.support.enums.Scope;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "permissions")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    UUID id;

    @Column(name = "code", nullable = false)
    String code;

    @Column(name = "resource_code", nullable = false)
    String resourceCode;

    @Column(name = "scope", nullable = false)
    @Enumerated(EnumType.STRING)
    Scope scope;

    @Column(name = "group_permission_id")
    UUID groupPermissionId;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    EntityStatus status;
}
