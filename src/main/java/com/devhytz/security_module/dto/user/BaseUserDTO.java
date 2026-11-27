package com.devhytz.security_module.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

// Esta clase esta creada para no repetir el código en UPDATEDTO Y CREATEDTO
// lo que sucede es que los atributos de creación y actualización serian los mismos, excepto la contraseña
// por tanto, tanto el nombre como el email lo heredan tal cual, pero la contraseña la implementan como sea necesario alla
// esta es una clara aplicación de abstracción, recordando que en la abstracción se heredan atributos y firmas (métodos)
// en este caso solo atributos (name y email)


// * Recordar también que este tipo de DTO son los REQUEST (de entrada), de los cuales
// se toman los datos que llegan desde el frontend con la solicitud de UPDATE o CREATE

public abstract class BaseUserDTO {

    @NotBlank(
            message = "El nombre es obligatorio"
    )
    @Size(
            min = 2,
            max = 100,
            message = "El nombre debe tener entre 2 y 100 caracteres"
    )
    private String name;

    @NotBlank(
            message = "El email es obligatorio"
    )
    @Email(
            message = "El email no tiene un formato válido"
    )
    private String email;
}
