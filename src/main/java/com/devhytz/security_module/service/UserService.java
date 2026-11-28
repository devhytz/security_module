package com.devhytz.security_module.service;

import com.devhytz.security_module.dto.user.CreateUserDTO;
import com.devhytz.security_module.dto.user.UpdateUserDTO;
import com.devhytz.security_module.dto.user.UserResponseDTO;
import com.devhytz.security_module.dto.user.UserSessionsResponseDTO;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.mapper.UserMapper;
import com.devhytz.security_module.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;


import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;  // -> Inversión de dependencias
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDTO create(CreateUserDTO dto) { 

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "Ya existe un usuario con este email");
        }

        String encodedPassword = passwordEncoder.encode(dto.getPassword());

        User user = userMapper.toEntity(dto, encodedPassword); // -> Primero pasamos el usuario del DTO (en el que llego) a entidad
        User savedUser = userRepository.save(user); // y ahora sí se guarda

        return userMapper.toResponseDTO(savedUser); // Reconvertimos el usuario a DTO y lo retornamos por si se desea mostrar en el frontend

    }

    public List<UserResponseDTO> findAll() {

        List<User> users = userRepository.findAll(); // Traemos todos los usuarios de la base de datos
        return userMapper.toResponseDTOList(users); // convertimos a los usuarios en DTO´s (sin contraseña) y los retornamos

    }

    private User findUser(Long id) { // -> Método de uso interno (solo en la clase service) para hallar un usuario

        return userRepository.findById(id).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Usuario no encontrado con id: " + id));

    }

    public UserResponseDTO findById(Long id) {

        User user = findUser(id); // Aquí empleamos el método anterior el cual es privado de clase para traer un usuario especifico

        return userMapper.toResponseDTO(user); // Convertimos el usuario a DTO y lo retornamos

    }

    public UserResponseDTO update(Long id, UpdateUserDTO dto) {

        User user = findUser(id); // Traemos al usuario

        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), id)) { // Verificamos que el nuevo correo no este asignado a alguien más
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "El email pertenece a otro usuario"); 
        }

        userMapper.updateBasicData(dto, user);

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {

            String encodedPassword = passwordEncoder.encode(dto.getPassword());

            user.setPassword(encodedPassword);
        }  


        userMapper.updateEntity(dto, user); // Convertimos el usuario en entidad
        User updatedUser = userRepository.save(user); // guardamos la entidad del usuario en la base de datos


        return userMapper.toResponseDTO(updatedUser); // Reconvertimos a DTO y lo enviamos al frontend (el usuario actualizado)

    }

    public void delete(Long id) { // Eliminación de un usuario

        User user = findUser(id); 
        userRepository.delete(user);

    }

    public UserSessionsResponseDTO findByIdAndSessions(Long id) {
        User user = userRepository.findWithSessionsById(id).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND,"Usuario no encontrado con id: " + id));

        return userMapper.toSessionsResponseDTO(user);
    }

}