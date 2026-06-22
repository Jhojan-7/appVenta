package pe.edu.unasam.salesapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // 1. Creamos el "Motor" de encriptación Bcrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Desactivamos el bloqueo por defecto para que tu sistema siga funcionando igual
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desactivamos CSRF temporalmente para permitir peticiones POST desde JS
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // Permitimos todas las rutas (tu JS "seguridad.js" ya hace de guardián)
                );

        return http.build();
    }
}