package pe.edu.unasam.salesapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class PasswordConfig {

    // Creamos el "Motor" de encriptación Bcrypt para inyectarlo en los Services
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Apagamos el login de Spring Security
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desactiva la protección CSRF
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // Permite TODAS las peticiones (nuestro Interceptor hará el trabajo de seguridad)
                )
                .formLogin(form -> form.disable()) // clave para que no aparezca "Please sign in"!
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}