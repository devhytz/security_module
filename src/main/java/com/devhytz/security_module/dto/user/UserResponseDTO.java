package com.devhytz.security_module.dto.user;

import lombok.Value;

// Este es el DTO que se utiliza para ENVIAR información al frontend o a otro microservicio
@Value
public class UserResponseDTO {
    Long id;
    String name;
    String email;
    Boolean twoFactorEnabled;
}