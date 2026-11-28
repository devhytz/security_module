package com.devhytz.security_module.repository;

import com.devhytz.security_module.entity.User;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> { // -> Extiende de JPA que es la interface de Spring Boot

    // Por defecto al implementar la interface de JPA se obtienen los siguientes métodos:
    // save() -> Guardar una entidad en la base de datos
    // findAll() -> Obtener todos los usuarios como entidad
    // findById() -> Obtener un usuario en especifico como entidad por medio de su id
    // delete() -> Eliminar un usuario de la base de datos
    // existsById() -> Verificar si existe un usuario por medio de su id

    boolean existsByEmail(String email); // -> Saber si existe un usuario por medio de su email
                                                                // Métodos personalizados que sirven por claves en sus nombres
    boolean existsByEmailAndIdNot(String email, Long id); // -> Verifica si existe otro usuario con ese mismo correo electrónico.

    @EntityGraph(attributePaths = {"sessions"})
    Optional<User> findWithSessionsById(Long id);

    Optional<User> findByEmail(String email);
}
