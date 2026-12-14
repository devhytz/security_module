package com.devhytz.security_module.dto.Otp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpRequestDTO(@NotBlank @Pattern (regexp = "\\d{6}") String code)

{}