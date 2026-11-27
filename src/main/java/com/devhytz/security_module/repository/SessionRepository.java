package com.devhytz.security_module.repository;

import com.devhytz.security_module.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findAllByUserId(Long userId); // Encontrar todas las sesiones del usuario por medio de id de usuario

    Optional<Session> findByIdAndUserId(Long sessionId, Long userId); // Encontrar una sesion por su id y por la id de un usuario

    boolean existsByToken(String token); // Saber si existe la session por medio de un token

    boolean existsByTokenAndIdNot(String token, Long id); // Saber si existe otra session por el token y el id de la session

}