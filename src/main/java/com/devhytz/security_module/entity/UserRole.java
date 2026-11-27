package com.devhytz.security_module.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_roles", 

    uniqueConstraints = 
    {@UniqueConstraint

        // Esta restricción garantiza que un usuario no tenga dos veces el mismo rol

        (name = "uk_user_role", columnNames = {"user_id", "role_id"})

    }

)

@Getter
@Setter
@NoArgsConstructor

// Esta es la clase intermedia que sale de la relación N:N entre USER y ROLE
// como podemos ver simplemente guarda los id´s de las 2 entidades que tienen la relación.
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

}