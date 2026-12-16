package com.devhytz.security_module.config;

import org.springframework.security.config.Customizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.devhytz.security_module.authorization.DynamicAuthorizationManager;

import lombok.RequiredArgsConstructor;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Para leer el valor de la ruta del frontend
import org.springframework.beans.factory.annotation.Value;

import java.util.List;


@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    @Value("${frontend}")
    private List<String> allowedOrigins; // Rutas que se les permite CORS

    private final DynamicAuthorizationManager dynamicAuthorizationManager;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // -> Configura la encriptación de la clave (12 caracteres)
        // una buena practica es utilizar 10 o 12,
        // Costo mayor -> Mas trabajo para generar y comprobar el hash -> mayor dificultad para ataques masivos
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // CSRF es una protección contra determinados ataques que utilizan peticiones realizadas desde el navegador de un usuario
        http.
                cors(Customizer.withDefaults()) // Activación del CORS


                .csrf(csrf -> csrf.disable()) // -> http es un objeto de security



                // sessionManagement STATELESS quiere decir que el servidor no necesita mantener una sesion HTTP
                // para cada usuario, sino que el cliente envia su JWT en cada peticion protegida
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth.requestMatchers("/auth/login").permitAll().requestMatchers("/auth/register").permitAll().requestMatchers("/users").permitAll().anyRequest().access(dynamicAuthorizationManager))

                // Esta configuración es equivalente conceptualmente a decir que todas
                // las peticiones estan permitidas

                //.authorizeHttpRequests(auth -> auth
                //.requestMatchers("/api/auth/**").permitAll()
                //.anyRequest().authenticated()
                //) -> quiere decir que se permite acceso al auth para todos
                // pero para los demas endpoints deben estar autenticados

                // Activa la autenticación mediante JWT
                // permite que el backend reciba tokens JWT y los valide automaticamente
                // antes de permitir el acceso a los endpoints protegidos
                .oauth2ResourceServer(resourceServer -> resourceServer.jwt(Customizer.withDefaults()));

        return http.build();

    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        // Este objeto es para realizar una configuración al CORS.
        CorsConfiguration configuration = new CorsConfiguration();

        // Orígenes desde los que permitimos peticiones
        configuration.setAllowedOrigins(allowedOrigins);

        // Métodos HTTP permitidos
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        // Cabeceras permitidas
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept"
        ));

        // No necesitamos cookies para autenticación mediante Bearer JWT
        configuration.setAllowCredentials(false);

        // Para definir a que rutas se le va a aplicar CORS
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // Aplica esta configuración CORS a todas las rutas de mi backend.
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }



}