package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;
import pe.edu.unasam.salesapp.services.ReporteService;
import pe.edu.unasam.salesapp.services.TurnoCajaService;
import pe.edu.unasam.salesapp.services.VentaService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private ReporteService reporteService;

    @Autowired
    private TurnoCajaService turnoCajaService;

    @Autowired
    private VentaService ventaService;

    // ==========================================
    // DASHBOARD DUEÑO (Estratégico)
    // ==========================================
    @GetMapping("/dueno")
    public String mostrarDashboardDueno(Model model) {
        Map<String, Object> datosHoy = reporteService.generarDatosReporte("diario", null, null);
        model.addAllAttributes(datosHoy);

        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();
        if (turnoOpt.isPresent()) {
            TurnoCaja turnoActivo = turnoOpt.get();
            model.addAttribute("turnoActivo", turnoActivo);
            model.addAttribute("cajaEstado", "ABIERTA");

            String cajeroActual = (turnoActivo.getColaborador() != null)
                    ? turnoActivo.getColaborador().getNombres() + " " + turnoActivo.getColaborador().getApellidoPaterno()
                    : "Cajero no asignado";
            model.addAttribute("cajeroActual", cajeroActual);

            List<Venta> ventasTurno = ventaService.listarVentasPorTurno(turnoActivo.getIdTurnosCaja());
            if (ventasTurno != null && ventasTurno.size() > 5) {
                model.addAttribute("ultimasVentas", ventasTurno.subList(0, 5));
            } else {
                model.addAttribute("ultimasVentas", ventasTurno);
            }
        } else {
            model.addAttribute("cajaEstado", "CERRADA");
            model.addAttribute("cajeroActual", "Ninguno (Caja cerrada)");
            model.addAttribute("ultimasVentas", new ArrayList<>());
        }

        return "dashboardDueno";
    }

    // ==========================================
    // DASHBOARD CAJERO (Operativo)
    // ==========================================
    @GetMapping("/cajero")
    public String mostrarDashboardCajero(Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isPresent()) {
            TurnoCaja turnoActivo = turnoOpt.get();
            model.addAttribute("turnoActivo", turnoActivo);
            model.addAttribute("cajaEstado", "ABIERTA");

            // 1. Obtenemos todas las ventas exclusivas de este turno
            List<Venta> todasVentasTurno = ventaService.listarVentasPorTurno(turnoActivo.getIdTurnosCaja());

            // 2. Sumamos cuánto ha recaudado el cajero hoy
            BigDecimal totalVentasTurno = BigDecimal.ZERO;
            if (todasVentasTurno != null) {
                for (Venta v : todasVentasTurno) {
                    if (v.getMontoTotal() != null) {
                        totalVentasTurno = totalVentasTurno.add(v.getMontoTotal());
                    }
                }
            }
            model.addAttribute("totalVentasTurno", totalVentasTurno);

            // 3. Pasamos las últimas 5 ventas para su monitor de auditoría rápida
            if (todasVentasTurno != null && todasVentasTurno.size() > 5) {
                model.addAttribute("ultimasVentas", todasVentasTurno.subList(0, 5));
            } else {
                model.addAttribute("ultimasVentas", todasVentasTurno);
            }

        } else {
            // Si no ha abierto caja aún, todo va en cero
            model.addAttribute("turnoActivo", null);
            model.addAttribute("cajaEstado", "CERRADA");
            model.addAttribute("totalVentasTurno", BigDecimal.ZERO);
            model.addAttribute("ultimasVentas", new ArrayList<>());
        }

        return "dashboardCajero";
    }
}