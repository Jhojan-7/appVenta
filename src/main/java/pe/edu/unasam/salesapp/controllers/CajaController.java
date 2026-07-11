package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.services.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@Controller
@RequestMapping("/transacciones") // Agrupa tus html en el módulo de transacciones
public class CajaController {

    @Autowired
    private TurnoCajaService turnoCajaService;

    @Autowired
    private CajaService cajaService;

    @Autowired
    private MovimientoCajaService movimientoCajaService;

    // 1. RUTA PARA MOVIMIENTOS EXTRAORDINARIOS (movimientos.html)
    @GetMapping("/movimientos")
    public String mostrarMovimientosCaja(Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isPresent()) {
            TurnoCaja turnoActivo = turnoOpt.get();
            model.addAttribute("turnoActivo", turnoActivo);

            // NUEVO: Enviamos el saldo actual para que JavaScript lo conozca
            model.addAttribute("saldoActual", turnoActivo.getMontoFinalSistema());

            model.addAttribute("listaMovimientos",
                    movimientoCajaService.listarMovimientosPorTurno(turnoActivo.getIdTurnosCaja()));
        } else {
            return "redirect:/transacciones/control-caja?error=Requiere+turno+activo";
        }

        model.addAttribute("nuevoMovimiento", new MovimientoCaja());
        return "movimientos";
    }

    // 2. RUTA PARA CONTROL DE TURNO, APERTURA Y ARQUEO (controlCaja.html)
    @GetMapping("/control-caja")
    public String mostrarControlCaja(@RequestParam(value = "error", required = false) String error, Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isPresent()) {
            model.addAttribute("turnoActivo", turnoOpt.get());
            model.addAttribute("cajaBloqueada", false);
        } else {
            model.addAttribute("cajaBloqueada", true);
            // Inyectamos las cajas de la BD para el <select> de apertura
            model.addAttribute("listaCajas", cajaService.listarCajasDisponibles());
        }

        if (error != null) {
            model.addAttribute("mensajeError", error);
        }

        return "controlCaja"; // Renderiza src/main/resources/templates/controlCaja.html
    }

    // --- ACCIONES FORMULARIOS (POST) ---

    @PostMapping("/caja/aperturar")
    public String abrirCaja(@RequestParam("idCaja") Integer idCaja,
                            @RequestParam("montoInicial") BigDecimal montoInicial) {
        turnoCajaService.aperturarTurno(idCaja, montoInicial, 2);
        // REDIRECCIÓN CORREGIDA: Apunta a tu VentaController principal
        return "redirect:/ventas";
    }

    @PostMapping("/caja/cerrar")
    public String cerrarCaja(@RequestParam("montoFisico") BigDecimal montoFisico) {
        turnoCajaService.cerrarTurno(montoFisico, null);
        return "redirect:/transacciones/control-caja";
    }

    // NUEVO POSTMAPPING PARA GUARDAR CON TRY-CATCH
    @PostMapping("/movimientos/guardar")
    public String guardarMovimiento(@ModelAttribute("nuevoMovimiento") MovimientoCaja movimiento,
                                    org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            movimientoCajaService.registrarMovimiento(movimiento);
            redirectAttributes.addFlashAttribute("mensajeExito", "Movimiento de caja registrado correctamente.");
        } catch (RuntimeException e) {
            // Si el servicio detecta saldo insuficiente, atrapamos el error aquí:
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/transacciones/movimientos";
    }

}