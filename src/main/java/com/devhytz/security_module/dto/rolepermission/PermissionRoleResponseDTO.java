package com.devhytz.security_module.dto.rolepermission;

import com.devhytz.security_module.dto.role.RoleResponseDTO;

import lombok.Value;

@Value
public class PermissionRoleResponseDTO {

    Long id;
    Long permissionId;
    RoleResponseDTO role;
}