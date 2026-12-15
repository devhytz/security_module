package com.devhytz.security_module.controller;

import com.devhytz.security_module.dto.Otp.OtpRequestDTO;
import com.devhytz.security_module.dto.auth.AuthResponseDTO;
import com.devhytz.security_module.dto.auth.LoginRequestDTO;
import com.devhytz.security_module.dto.user.CreateUserDTO;
import com.devhytz.security_module.service.AuthService;
import com.devhytz.security_module.service.EmailService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO dto) {
        
        return authService.login(dto);
    }

    @PostMapping("/register")
    public AuthResponseDTO register(@Valid @RequestBody CreateUserDTO dto) {

        return authService.register(dto);
    }


    @PostMapping("/verify-otp")
    public AuthResponseDTO verifyOtp(@Valid @RequestBody OtpRequestDTO dto) {

        return authService.twoFactorValidate(dto);
    }

}

