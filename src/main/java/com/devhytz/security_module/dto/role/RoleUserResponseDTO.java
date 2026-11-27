package com.devhytz.security_module.dto.role;

import com.devhytz.security_module.dto.user.UserResponseDTO;

import lombok.Value;

@Value
public class RoleUserResponseDTO {

    Long id;

    Long roleId;

    UserResponseDTO user;
}