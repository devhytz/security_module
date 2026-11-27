package com.devhytz.security_module.dto.user;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserDTO extends BaseUserDTO { 

    @Size(  min = 8, // -> Aquí la contraseña no es obligatoria para la actualización y esa es la diferencia con el DTO de CREATE
            message = "La contraseña debe tener mínimo 8 caracteres"
    )
    private String password;
}