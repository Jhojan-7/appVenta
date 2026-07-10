package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;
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
    @Autowired private TipoComprobanteService tipoComprobanteService;
    @Autowired private MetodoPagoService metodoPagoService;

    // 1. RUTA PARA EL PANEL DE VENTAS (ventas.html)
    @GetMapping("/ventas")
    public String mostrarPanelVentas(Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        // Regla de negocio: Si no hay caja abierta, lo mandamos al control de turnos obligatoriamente
        if (turnoOpt.isEmpty()) {
            return "redirect:/transacciones/control-caja?error=Debe+aperturar+caja+antes+de+vender";
        }

        if (!model.containsAttribute("venta")) {
            model.addAttribute("venta", new Venta());
        }
        model.addAttribute("tiposComprobante", tipoComprobanteService.listarTodos());
        model.addAttribute("metodosPago", metodoPagoService.listarTodos());
        model.addAttribute("turnoActivo", turnoOpt.get());
        // Aquí inyectarías tus productos cargados de la BD en el futuro
        return "ventas"; // Renderiza src/main/resources/templates/ventas.html
    }



    // 2. RUTA PARA MOVIMIENTOS EXTRAORDINARIOS (movimientos.html)
    @GetMapping("/movimientos")
    public String mostrarMovimientosCaja(Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isPresent()) {
            TurnoCaja turnoActivo = turnoOpt.get();
            model.addAttribute("turnoActivo", turnoActivo);
            model.addAttribute("listaMovimientos",
                    movimientoCajaService.listarMovimientosPorTurno(turnoActivo.getIdTurnosCaja()));
        } else {
            model.addAttribute("listaMovimientos", new ArrayList<>());
            return "redirect:/transacciones/control-caja?error=Requiere+turno+activo";
        }

        // Mandamos el objeto vacío para el formulario th:object
        model.addAttribute("nuevoMovimiento", new MovimientoCaja());
        return "movimientos"; // Renderiza src/main/resources/templates/movimientos.html
    }

    // 3. RUTA PARA CONTROL DE TURNO, APERTURA Y ARQUEO (controlCaja.html)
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

    // Cambia esto en los métodos POST de tu CajaController:
    @PostMapping("/caja/aperturar")
    public String abrirCaja(@RequestParam("idCaja") Integer idCaja,
                            @RequestParam("montoInicial") BigDecimal montoInicial) { // Cambiado a BigDecimal
        turnoCajaService.aperturarTurno(idCaja, montoInicial, 1);
        return "redirect:/transacciones/ventas";
    }

    @PostMapping("/caja/cerrar")
    public String cerrarCaja(@RequestParam("montoFisico") BigDecimal montoFisico) { // Cambiado a BigDecimal
        turnoCajaService.cerrarTurno(montoFisico, null);
        return "redirect:/transacciones/control-caja";
    }

    @PostMapping("/movimientos/guardar")
    public String guardarMovimiento(@ModelAttribute("nuevoMovimiento") MovimientoCaja movimiento) {
        movimientoCajaService.registrarMovimiento(movimiento);
        return "redirect:/transacciones/movimientos";
    }




}