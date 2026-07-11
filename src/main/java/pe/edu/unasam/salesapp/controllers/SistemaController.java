package pe.edu.unasam.salesapp.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SistemaController {

    private static long ultimoLatido = System.currentTimeMillis();
    private static boolean monitoreoIniciado = false;

    // CAMBIO A GET: Para evitar el bloqueo CSRF de Spring Security
    @GetMapping("/api/sistema/ping")
    public void recibirLatido() {
        ultimoLatido = System.currentTimeMillis();

        // Si es el primer latido que recibimos, encendemos el vigilante
        if (!monitoreoIniciado) {
            iniciarVigilante();
            monitoreoIniciado = true;
            System.out.println("👁️ Vigilante de apagado automático INICIADO.");
        }
    }

    private void iniciarVigilante() {
        Thread vigilante = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    long tiempoSinLatidos = System.currentTimeMillis() - ultimoLatido;

                    // Si pasaron más de 12 segundos, apagamos
                    if (tiempoSinLatidos > 12000) {
                        System.out.println("🛑 Se perdió conexión con la pestaña. Apagando Spring Boot...");
                        System.exit(0);
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        vigilante.setDaemon(true);
        vigilante.start();
    }
}




//package pe.edu.unasam.salesapp.controllers;
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//public class SistemaController {
//
//    private static long ultimoLatido = System.currentTimeMillis();
//
//    // El constructor inicia el vigilante automáticamente apenas arranca Java
//    public SistemaController() {
//        iniciarVigilante();
//        System.out.println("👁️ Vigilante de apagado automático INICIADO desde el arranque.");
//    }
//
//    @GetMapping("/api/sistema/ping")
//    public void recibirLatido() {
//        ultimoLatido = System.currentTimeMillis();
//    }
//
//    private void iniciarVigilante() {
//        Thread vigilante = new Thread(() -> {
//            // 1. Damos 45 segundos de "gracia" iniciales para que el sistema abra Chrome
//            // y el usuario tenga tiempo de ver el Login sin que se apague de golpe.
//            try {
//                Thread.sleep(45000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//
//            // 2. Comienza el monitoreo estricto
//            while (true) {
//                try {
//                    Thread.sleep(5000); // Revisa cada 5 segundos
//                    long tiempoSinLatidos = System.currentTimeMillis() - ultimoLatido;
//
//                    // Si pasan más de 15 segundos sin latidos, apaga el sistema
//                    if (tiempoSinLatidos > 15000) {
//                        System.out.println("🛑 Se perdió conexión con la pestaña. Apagando Spring Boot...");
//                        System.exit(0);
//                    }
//                } catch (InterruptedException e) {
//                    break;
//                }
//            }
//        });
//
//        vigilante.setDaemon(true);
//        vigilante.start();
//    }
//}