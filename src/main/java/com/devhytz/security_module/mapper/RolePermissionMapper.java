package com.devhytz.security_module.mapper;

import com.devhytz.security_module.dto.rolepermission.PermissionRoleResponseDTO;
import com.devhytz.security_module.dto.rolepermission.RolePermissionResponseDTO;
import com.devhytz.security_module.dto.role.RoleResponseDTO;
import com.devhytz.security_module.entity.Role;
import com.devhytz.security_module.entity.RolePermission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RolePermissionMapper {

    private final PermissionMapper permissionMapper;

    public RolePermissionResponseDTO toResponseDTO(RolePermission rolePermission) {

        return new RolePermissionResponseDTO(
                rolePermission.getId(),
                rolePermission.getRole().getId(),
                permissionMapper.toResponseDTO(rolePermission.getPermission())
        );
    }

    public List<RolePermissionResponseDTO> toResponseDTOList(List<RolePermission> rolePermissions) {

        return rolePermissions.stream()
                .map(this::toResponseDTO)
                .toList();

    }

    public PermissionRoleResponseDTO toPermissionRoleResponseDTO(RolePermission rolePermission) {

        Role role = rolePermission.getRole();

        return new PermissionRoleResponseDTO(
                rolePermission.getId(),
                rolePermission.getPermission().getId(),
                new RoleResponseDTO(
                        role.getId(),
                        role.getName(),
                        role.getDescription()
                )
        );
    }

    public List<PermissionRoleResponseDTO> toPermissionRoleResponseDTOList(List<RolePermission> rolePermissions) {

        return rolePermissions.stream()
                .map(this::toPermissionRoleResponseDTO)
                .toList();
    }
}