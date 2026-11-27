package com.devhytz.security_module.dto.userrole;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

// Este DTO se crea basicamente para facilitar la asignación de un rol a un usuario
// en el postman se puede ver más clara la relación al tener el DTO
// id (de la relacion)
// userId
// roleId

public class AssignRoleRequestDTO {

    @NotNull(message = "El identificador del usuario es obligatorio")
    private Long userId;

    @NotNull(message = "El identificador del rol es obligatorio")
    private Long roleId;
    
}