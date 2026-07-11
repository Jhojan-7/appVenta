package pe.edu.unasam.salesapp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private SecurityInterceptor seguridadInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
         registry.addInterceptor(seguridadInterceptor)
                .addPathPatterns("/**") // El guardián vigilará TODAS las rutas por defecto
                .excludePathPatterns(
                        "/login",
                        "/inicio",
                        "/",
                        "/css/**",
                        "/js/**",
                        "/img/**", // Excluimos los recursos estáticos para que la página cargue su diseño
                        "/api/sistema/**"
                );
    }
}