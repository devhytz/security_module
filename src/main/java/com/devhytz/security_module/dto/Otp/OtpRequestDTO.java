package com.devhytz.security_module.dto.Otp;

import com.devhytz.security_module.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpRequestDTO(@NotBlank @Pattern (regexp = "\\d{6}") String code, User user)

{}