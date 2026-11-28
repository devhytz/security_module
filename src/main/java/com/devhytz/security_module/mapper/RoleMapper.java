package com.devhytz.security_module.mapper;

import com.devhytz.security_module.dto.role.RoleRequestDTO;
import com.devhytz.security_module.dto.role.RoleResponseDTO;
import com.devhytz.security_module.dto.rolepermission.RolePermissionsResponseDTO;
import com.devhytz.security_module.entity.Role;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RoleMapper {

    private final RolePermissionMapper rolePermissionMapper;

    public Role toEntity(RoleRequestDTO dto) {

        Role role = new Role();
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());

        return role;

    }

    public void updateEntity(RoleRequestDTO dto, Role role) {

        role.setName(dto.getName());
        role.setDescription(dto.getDescription());

    }

    public RoleResponseDTO toResponseDTO(Role role) {

        return new RoleResponseDTO(
                role.getId(),
                role.getName(),
                role.getDescription()
        );

    }

    public List<RoleResponseDTO> toResponseDTOList(List<Role> roles) {

        return roles.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public RolePermissionsResponseDTO toPermissionsResponseDTO(Role role) {
        return new RolePermissionsResponseDTO(
                role.getId(),
                role.getName(),
                role.getDescription(),
                rolePermissionMapper.toResponseDTOList(
                        role.getRolePermissions()
                )
        );
    }
    
}