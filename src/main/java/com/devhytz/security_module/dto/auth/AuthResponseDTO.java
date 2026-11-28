package com.devhytz.security_module.dto.auth;

import java.time.Instant;

public record AuthResponseDTO(

        String accessToken,
        String tokenType,
        Instant expiresAt) {

}