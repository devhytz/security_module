package com.devhytz.security_module.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devhytz.security_module.entity.Otp;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findByCodeHash(String codeHash);

    
}
