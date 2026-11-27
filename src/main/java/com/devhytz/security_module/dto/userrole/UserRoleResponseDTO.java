package com.devhytz.security_module.dto.userrole;

import com.devhytz.security_module.dto.role.RoleResponseDTO;

import lombok.Value;

@Value
public class UserRoleResponseDTO {

    Long id;
    Long userId;
    RoleResponseDTO role;
    
}