package com.online.pdai.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.online.pdai.dto.request.RoleRequest;
import com.online.pdai.dto.response.Response;
import com.online.pdai.dto.response.RoleDTO;
import com.online.pdai.service.RoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "API quản lý role và permission gắn kèm")
public class RoleController {
    private final RoleService roleService;

    @PostMapping("/create")
    @Operation(summary = "Tạo role mới (kèm danh sách permission)")
    public Response<RoleDTO> create(@Valid @RequestBody RoleRequest request) {
        return Response.of(roleService.create(request));
    }

    @PutMapping("/update")
    @Operation(summary = "Cập nhật role và permission")
    public Response<RoleDTO> update(@Valid @RequestBody RoleRequest request) {
        return Response.of(roleService.update(request));
    }

    @PutMapping("/lock/{id}")
    @Operation(summary = "Khóa role")
    public Response<Void> lock(@PathVariable UUID id) {
        roleService.lock(id);
        return Response.ok();
    }

    @PutMapping("/unlock/{id}")
    @Operation(summary = "Mở khóa role")
    public Response<Void> unlock(@PathVariable UUID id) {
        roleService.unLock(id);
        return Response.ok();
    }
}
