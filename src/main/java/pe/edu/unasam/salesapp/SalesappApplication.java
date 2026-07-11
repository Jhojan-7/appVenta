package pe.edu.unasam.salesapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import javax.swing.*;
import java.net.URL;

@SpringBootApplication
public class SalesappApplication {

    private static JFrame splashFrame;

    public static void main(String[] args) {
        // SOLUCIÓN 1: Forzar el modo gráfico en el sistema de propiedades de Java
        System.setProperty("java.awt.headless", "false");

        // SOLUCIÓN 2: Ejecutar el Splash en el hilo de interfaces de Java (EDT).
        // Esto permite que el GIF se dibuje y anime de forma independiente a Spring Boot.
        SwingUtilities.invokeLater(() -> mostrarSplashScreen());

        // SOLUCIÓN 3: Modificar el arranque de Spring Boot para prohibirle que apague los gráficos
        SpringApplication app = new SpringApplication(SalesappApplication.class);
        app.setHeadless(false); // <-- ¡Esto es vital! Detiene el bloqueo automático de Spring
        app.run(args);
    }

    private static void mostrarSplashScreen() {
        try {
            splashFrame = new JFrame();
            splashFrame.setUndecorated(true); // Quitar bordes y barra superior

            // REVISIÓN DE RUTA: Asegúrate de que el archivo esté exactamente en:
            // src/main/resources/img/splash.gif
            URL imgUrl = SalesappApplication.class.getResource("/static/img/splash.gif");

            if (imgUrl != null) {
                ImageIcon icon = new ImageIcon(imgUrl);
                JLabel label = new JLabel(icon);
                splashFrame.add(label);

                // Ajustar tamaño exacto y centrar
                splashFrame.setSize(icon.getIconWidth(), icon.getIconHeight());
                splashFrame.setLocationRelativeTo(null);

                // Forzar a que la ventana flote por encima de cualquier otra aplicación mientras carga
                splashFrame.setAlwaysOnTop(true);

                splashFrame.setVisible(true);
            } else {
                System.out.println("⚠️ ERROR CRÍTICO: No se encontró el archivo en 'src/main/resources/img/splash.gif'");
                System.out.println("👉 Si lo pusiste dentro de static, la ruta debe ser '/static/img/splash.gif'");
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error en el hilo del Splash: " + e.getMessage());
        }
    }

    @EventListener({ApplicationReadyEvent.class})
    public void alEstarListo() {
        // Cerramos la ventana de manera segura dentro del hilo de interfaces
        SwingUtilities.invokeLater(() -> {
            if (splashFrame != null) {
                splashFrame.dispose();
            }
        });

        // Abrimos el navegador
        abrirNavegador("http://localhost:8080");
    }

    private void abrirNavegador(String url) {
        try {
            Runtime.getRuntime().exec("cmd /c start " + url);
            System.out.println("✅ Sistema iniciado con éxito.");
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo abrir el navegador automáticamente: " + e.getMessage());
        }
    }
}