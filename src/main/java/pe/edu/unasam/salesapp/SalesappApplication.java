package pe.edu.unasam.salesapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SalesappApplication {

    public static void main(String[] args) {
        // 1. Iniciar el servidor de Spring Boot (Tomcat)
        SpringApplication.run(SalesappApplication.class, args);

        // 2. Ejecutar el truco para abrir el navegador automáticamente
        abrirNavegador("http://localhost:8080");
    }

    /**
     * Método auxiliar que envía un comando al sistema operativo (Windows)
     * para abrir la URL en el navegador predeterminado del usuario (Chrome, Edge, etc.)
     */
    private static void abrirNavegador(String url) {
        try {
            // Comando nativo de Windows para abrir enlaces
            Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            System.out.println("✅ Sistema iniciado. Abriendo navegador en: " + url);
        } catch (Exception e) {
            // Si ocurre algún error (por ejemplo, si se ejecuta en Linux o Mac),
            // el sistema no se caerá, solo mostrará este mensaje en la consola.
            System.out.println("⚠️ No se pudo abrir el navegador automáticamente.");
            System.out.println("👉 Por favor, ingrese manualmente a: " + url);
        }
    }
}