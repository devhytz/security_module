package com.devhytz.security_module.dto.user;

import lombok.Value;

import java.util.List;

import com.devhytz.security_module.dto.userrole.UserRoleResponseDTO;

@Value

// Para enviar al usuario con una lista de sus roles

public class UserRolesResponseDTO {

    Long id;
    String name;
    String email;
    List<UserRoleResponseDTO> roles;

}