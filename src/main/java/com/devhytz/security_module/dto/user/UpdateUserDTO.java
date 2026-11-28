package com.devhytz.security_module.dto.user;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserDTO extends BaseUserDTO { 

    @Size(min = 8, max = 72, message = "La contraseña debe tener mínimo 8 caracteres")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])\\S{8,72}$", message = "La contraseña debe contener al menos una mayúscula, " + "una minúscula, un número y un carácter especial, " + "sin espacios")
    private String password;
}