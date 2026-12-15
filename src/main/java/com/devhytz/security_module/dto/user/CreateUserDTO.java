package com.devhytz.security_module.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserDTO extends BaseUserDTO { // extendes = heredar de una clase abstracta

    @NotBlank(message = "La contraseña es obligatoria") // -> Como se puede evidenciar la única diferencia con el UPDATE, es que la contraeña es obligatoria.
    @Size(min = 8, max = 72, message = "La contraseña debe tener mínimo 8 caracteres")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])\\S{8,72}$", message = "La contraseña debe contener al menos una mayúscula, " + "una minúscula, un número y un carácter especial, " + "sin espacios")
    private String password;

    private boolean twoFactorEnabled;


    
}