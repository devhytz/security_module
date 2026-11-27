package com.devhytz.security_module.dto.session;

import lombok.Value;

import java.time.LocalDateTime;

@Value
public class SessionResponseDTO {

    Long id;
    String token;
    LocalDateTime expiration;
    String code2FA;

}