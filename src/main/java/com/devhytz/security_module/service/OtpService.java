package com.devhytz.security_module.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.devhytz.security_module.dto.Otp.OtpRequestDTO;
import com.devhytz.security_module.dto.Otp.OtpResponseDTO;
import org.springframework.stereotype.Service;

import com.devhytz.security_module.entity.Otp;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.repository.OtpRepository;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Service 
@RequiredArgsConstructor 
public class OtpService {

    @Value("${security.otp.secret}")
    private String otpSecret;
    private final OtpRepository otpRepository;
    // Esto para no tener que crear el bean
    private final SecureRandom secureRandom = new SecureRandom();
    private final JwtService jwtService;


    // Generamos el código
    private String generateOtp() {
        int code = secureRandom.nextInt(1_000_000);
        return String.format("%06d", code);
    }

    // Este algoritmo sirve para hashear el código
    private String hmacSha256(String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                otpSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] hash = mac.doFinal(code.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al hashear el OTP", e);
        }
    }

    @Transactional(noRollbackFor = ApplicationException.class)
    public void assignOtp(User user) {

        String codeUnHashed = generateOtp();
        String codeHashed = hmacSha256(codeUnHashed);

        Otp otpNew = new Otp();

        otpNew.setCreatedAt(LocalDateTime.now());
        otpNew.setCodeHash(codeHashed);
        otpNew.setUser(user);
        otpNew.setExpiration(LocalDateTime.now().plusSeconds(90)); // Expira a los 90 segundos

        otpRepository.save(otpNew);

        // esperando lógica para enviarlo
    }

    // Estas operaciones pertenecen a una misma transacción.
    // Si todo sale bien, confirma los cambios.
    // Si ocurre un error que requiere rollback, revierte los cambios».
    // Por ejemplo cuando lance la excepcion igual se va a guardar el aumento de intentos.
    @Transactional(noRollbackFor = ApplicationException.class)
    public OtpResponseDTO verifyOtp(OtpRequestDTO otpRequestDTO) {

        String code = otpRequestDTO.code();

        Otp otpToValidate = otpRepository.findByCodeHash(hmacSha256(otpRequestDTO.code())).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "No se encontró un código registrado."));


        // Las validaciones las hice de esta manera para saber que falló en un futuro, aunque perfectamente pudieron ir integradas para ahorrar lineas
        if (otpToValidate.getAttemtps() < 5 ) {

            LocalDateTime validTime = otpToValidate.getExpiration();

            if (LocalDateTime.now().isBefore(validTime) && LocalDateTime.now().isAfter(otpToValidate.getCreatedAt())) {

                if (otpToValidate.getVerifiedAt() == null) {

                    otpToValidate.setVerifiedAt(LocalDateTime.now());

                    OtpResponseDTO otpResponseDTO = new OtpResponseDTO(true,"Código verificado correctamente");

                    return otpResponseDTO;


                } else {
                    throw new ApplicationException(ErrorCase.UNAUTHORIZED, "El código ya fue usado anteriormente.");
                }

            } else {
                throw new ApplicationException(ErrorCase.UNAUTHORIZED, "El código ya expiró.");
            }

        } else {
            throw new ApplicationException(ErrorCase.UNAUTHORIZED, "Haz superado los intentos permitidos.");
        }

    }

    private void increaseAttemps(Otp otp) {
        int newAttemps = otp.getAttemtps() + 1;     // ESTO QUEDA PENDIENTE DE INTEGRAR
        otp.setAttemtps(newAttemps);
        otpRepository.save(otp);
    }

    
}