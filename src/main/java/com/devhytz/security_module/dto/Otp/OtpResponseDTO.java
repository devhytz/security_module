package com.devhytz.security_module.dto.Otp;

public record OtpResponseDTO(boolean verified, String message) // se indica si fue verificado o no y un mensaje para mostrar
    
{}
