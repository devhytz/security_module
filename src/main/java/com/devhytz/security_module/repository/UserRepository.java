package com.devhytz.security_module.repository;

import com.devhytz.security_module.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> { // -> Extiende de JPA que es la interface de Spring Boot

    boolean existsByEmail(String email);
                                                                // Métodos personalizados que sirven por claves en sus nombres
    boolean existsByEmailAndIdNot(String email, Long id);
}
