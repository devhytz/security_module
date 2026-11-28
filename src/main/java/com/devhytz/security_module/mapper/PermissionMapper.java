package com.devhytz.security_module.mapper;

import com.devhytz.security_module.dto.permission.PermissionRequestDTO;
import com.devhytz.security_module.dto.permission.PermissionResponseDTO;
import com.devhytz.security_module.entity.Permission;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PermissionMapper {

    public Permission toEntity(PermissionRequestDTO dto) {
        Permission permission = new Permission();
        permission.setUrl(dto.getUrl());
        permission.setMethod(dto.getMethod());
        return permission;
    }

    public void updateEntity(
            PermissionRequestDTO dto,
            Permission permission) {

        permission.setUrl(dto.getUrl());
        permission.setMethod(dto.getMethod());
    }

    public PermissionResponseDTO toResponseDTO(Permission permission) {
        return new PermissionResponseDTO(
                permission.getId(),
                permission.getUrl(),
                permission.getMethod()
        );
    }

    public List<PermissionResponseDTO> toResponseDTOList(
            List<Permission> permissions) {

        return permissions.stream()
                .map(this::toResponseDTO)
                .toList();
    }
}