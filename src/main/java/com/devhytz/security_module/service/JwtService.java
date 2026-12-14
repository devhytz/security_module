package com.devhytz.security_module.service;


import com.devhytz.security_module.dto.auth.AuthResponseDTO;
import com.devhytz.security_module.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    private static final Duration TOKEN_DURATION = Duration.ofMinutes(40);

    private final JwtEncoder jwtEncoder;

    public AuthResponseDTO generateToken(User user) {

        Instant now = Instant.now();
        Instant expiresAt = now.plus(TOKEN_DURATION);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("security_module") // -> Quien emite el token
                .subject(user.getId().toString()) // -> Identifica al usuario
                .issuedAt(now) // -> Cuando se generó
                .expiresAt(expiresAt) // -> Cuando expira
                .id(UUID.randomUUID().toString()) // -> Identificador único del token
                .claim("email", user.getEmail()) // -> Agrega información personalizada, en este caso el email
                .build(); // -> Se construye el conjunto de claims

                // Ejemplo: 
                // {
                //    "iss": "ms-security",
                //    "sub": "15",
                //    "iat": 1795802400,
                //    "exp": 1795802460,
                //    "jti": "identificador-unico",
                //    "email": "usuario@correo.com"
                // }

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256) // -> Indica que algoritmo se utilizo
                .build(); // Se construye el header

        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,  // El header de arriba
                        claims // las claims de arriba
                        // finalmente queda generado el token
                )
        );

        return new AuthResponseDTO(
                false,
                jwt.getTokenValue(),
                "Bearer",   // -> Se devuelve todo construido
                expiresAt
        );
    }
}