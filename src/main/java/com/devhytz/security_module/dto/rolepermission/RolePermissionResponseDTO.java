package com.devhytz.security_module.dto.rolepermission;

import com.devhytz.security_module.dto.permission.PermissionResponseDTO;

import lombok.Value;

@Value
public class RolePermissionResponseDTO {

    Long id;
    Long roleId;
    PermissionResponseDTO permission;

}