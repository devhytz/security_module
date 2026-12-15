package com.devhytz.security_module.service;

import com.devhytz.security_module.interfaces.MessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpNotificationService {

    private final MessageSender messageSender;

    public void sendOtp(String email, String otp) {

        messageSender.sendMessage(email,"Código de verificación", "Tu código de verificación es: " + otp);
    }
}