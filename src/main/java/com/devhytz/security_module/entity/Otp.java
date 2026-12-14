package com.devhytz.security_module.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "otps")
@Setter 
@Getter
@NoArgsConstructor  
public class Otp {

    // Se toma la decisión de inicializar las variables aquí para mantener la división de responsabilidades, y que el service
    // solo se encargue de la lógica de negocio

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String codeHash;

    private LocalDateTime expiration = LocalDateTime.now().plusSeconds(90);

    private int attemtps = 0;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime verifiedAt;

}
