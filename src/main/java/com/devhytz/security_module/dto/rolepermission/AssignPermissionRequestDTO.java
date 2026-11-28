package com.devhytz.security_module.dto.rolepermission;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

// Esta es la solicitud que se realiza desde el frontend para asignar un permiso a un rol
public class AssignPermissionRequestDTO {

    @NotNull(message = "El identificador del rol es obligatorio")
    private Long roleId;

    @NotNull(message = "El identificador del permiso es obligatorio")
    private Long permissionId;
}
