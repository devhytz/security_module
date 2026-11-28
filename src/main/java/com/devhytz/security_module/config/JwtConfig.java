package com.devhytz.security_module.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(@Value("${security.jwt.secret}") String secret) {

        byte[] secretBytes = secret.getBytes(
                StandardCharsets.UTF_8
        );

        if (secretBytes.length < 32) {
            throw new IllegalStateException("La clave JWT debe tener al menos 32 bytes");
        }

        // Aquí se crea la clave criptográfica
        return new SecretKeySpec(secretBytes,"HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {

        // JWK significa JSON Web Key. Es un formato estándar para representar claves criptográficas utilizadas con JWT
        OctetSequenceKey jwk = new OctetSequenceKey.Builder(jwtSecretKey.getEncoded()).build();

        // Crea un conjunto de claves que no puede modificarse
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));

        // Este es el codificador
        // genera jwt y firma con JWT_SECRET
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

        // Aquí se decodifica y valida el JWT

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();

        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("security_module"));

        return decoder;
    }
}