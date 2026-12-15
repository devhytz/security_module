package com.devhytz.security_module.mapper;

import com.devhytz.security_module.dto.user.CreateUserDTO;
import com.devhytz.security_module.dto.user.UpdateUserDTO;
import com.devhytz.security_module.dto.user.UserResponseDTO;
import com.devhytz.security_module.dto.user.UserSessionsResponseDTO;
import com.devhytz.security_module.entity.User;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import java.util.List;

// El mapper nos ayuda cuando queremos ocultar información, por ejemplo si no queremos mostrar la contraseña
// evidentemente esto nos favorece mucho en las vistas, por ejemplo a la hora de listar los usuarios
// también por medio de los metodos del mapper se hace mucho más facil convertirlos en DTO o entidades
// se convierte en entidad para guardarlos en la base de datos y dto para mostrarlos a otro microservicio.

@Component
@RequiredArgsConstructor 
public class UserMapper {

    private final SessionMapper sessionMapper;

    public User toEntity(CreateUserDTO dto, String encodedPassword) { // -> Conversión del DTO a ENTITY
        User user = new User(); // crea un nuevo usuario vacio

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());        // Llena ese usuario vacio con los atributos que toma del DTO
        user.setPassword(encodedPassword);
        user.setTwoFactorEnabled(dto.isTwoFactorEnabled());

        return user;
    }

    public void updateBasicData(UpdateUserDTO dto, User user) {
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
    }

    public void updateEntity(UpdateUserDTO dto, User user) { // -> Conversión del UpdateDTO a User (en el service se emplea y se ve mejor su uso)
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        if (dto.getPassword() != null) {
            user.setPassword(dto.getPassword());
        }
    }

    public UserResponseDTO toResponseDTO(User user) { // -> Conversión de user a DTO
        return new UserResponseDTO(
                user.getId(),
                user.getName(),         // Se contruye el UserResponseDTO con los atributos del usuario pasado como arguento
                user.getEmail(),
                user.isTwoFactorEnabled()
        );
    }

    public List<UserResponseDTO> toResponseDTOList(List<User> users) { // -> Construye una lista de DTO´s
        return users.stream()
                .map(this::toResponseDTO)   // Lo que hace es que le quita la contraseña a los usuarios para poderlos listar sin peligro
                .toList();
    }

    public UserSessionsResponseDTO toSessionsResponseDTO(User user){

        return new UserSessionsResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            sessionMapper.toResponseDTOList(user.getSessions())
        );
    }
}