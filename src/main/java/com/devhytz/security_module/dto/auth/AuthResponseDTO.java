package com.devhytz.security_module.dto.auth;

import java.time.Instant;

public record AuthResponseDTO(

        boolean requiresTwoFactor,
        String accessToken,
        String tokenType,
        Instant expiresAt) {

}