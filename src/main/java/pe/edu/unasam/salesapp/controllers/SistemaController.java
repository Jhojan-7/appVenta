//package pe.edu.unasam.salesapp.controllers;
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//public class SistemaController {
//
//    private static long ultimoLatido = System.currentTimeMillis();
//    private static boolean monitoreoIniciado = false;
//    private static boolean cierreSolicitado = false; // Nueva bandera de cierre
//
//    @GetMapping("/api/sistema/ping")
//    public void recibirLatido() {
//        ultimoLatido = System.currentTimeMillis();
//        cierreSolicitado = false; // Si llega un latido, cancelamos cualquier cierre (fue un F5)
//
//        if (!monitoreoIniciado) {
//            iniciarVigilante();
//            monitoreoIniciado = true;
//            System.out.println("👁️ Vigilante de apagado automático INICIADO.");
//        }
//    }
//
//    // Nuevo endpoint: Recibe el aviso instantáneo de que la ventana se está cerrando
//    @GetMapping("/api/sistema/desconectar")
//    public void solicitarDesconexion() {
//        cierreSolicitado = true;
//    }
//
//    private void iniciarVigilante() {
//        Thread vigilante = new Thread(() -> {
//            while (true) {
//                try {
//                    Thread.sleep(5000); // Revisa cada 5 segundos
//
//                    // CASO 1: El usuario cerró la pestaña (o apretó F5)
//                    if (cierreSolicitado) {
//                        System.out.println("⚠️ Señal de cierre detectada. Esperando confirmación...");
//                        // Esperamos 4 segundos. Si fue un F5, la página ya cargó y mandó un ping que puso 'cierreSolicitado' en false.
//                        Thread.sleep(4000);
//
//                        if (cierreSolicitado) { // Si sigue en true, cerraron de verdad
//                            System.out.println("🛑 Ventana cerrada. Apagando Spring Boot...");
//                            System.exit(0);
//                        } else {
//                            System.out.println("🔄 Falsa alarma (Fue una recarga de página).");
//                        }
//                    }
//
//                    // CASO 2: Tolerancia para pestañas dormidas/inactivas
//                    // Le damos 90 segundos de vida libre para que minimices el sistema sin que se apague.
//                    long tiempoSinLatidos = System.currentTimeMillis() - ultimoLatido;
//                    if (tiempoSinLatidos > 90000) {
//                        System.out.println("🛑 Tiempo de inactividad extrema agotado. Apagando sistema...");
//                        System.exit(0);
//                    }
//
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