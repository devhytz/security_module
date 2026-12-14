package com.devhytz.security_module.service;

import com.devhytz.security_module.dto.Otp.OtpRequestDTO;
import com.devhytz.security_module.dto.Otp.OtpResponseDTO;
import com.devhytz.security_module.dto.auth.AuthResponseDTO;
import com.devhytz.security_module.dto.auth.LoginRequestDTO;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;

    public AuthResponseDTO login(LoginRequestDTO dto) {


        // Trae al usuario por medio del email, sino devuelve unauthorized

        User user = userRepository.findByEmail(dto.getEmail()).orElseThrow(this::unauthorized);

        if (user.isTwoFactorEnabled()) {

            boolean validPassword = passwordEncoder.matches(dto.getPassword(), user.getPassword());

            if (!validPassword) {
                throw unauthorized();
            }

            otpService.assignOtp(user);
            return new AuthResponseDTO(true,null,null, null);
        }

        // Valida si las contraseñas son las mismas

        boolean validPassword = passwordEncoder.matches(dto.getPassword(), user.getPassword());

        if (!validPassword) {
            throw unauthorized();
        }

        return jwtService.generateToken(user);
    }

    private ApplicationException unauthorized() {
            return new ApplicationException(ErrorCase.UNAUTHORIZED, "Credenciales incorrectas");
    }

    public AuthResponseDTO twoFactorValidate(OtpRequestDTO dto) {

        OtpResponseDTO response = otpService.verifyOtp(dto);

        if (!response.verified()) {
            throw new ApplicationException(ErrorCase.UNAUTHORIZED, response.message());
        }

        return jwtService.generateToken(dto.user());
    }
    
}