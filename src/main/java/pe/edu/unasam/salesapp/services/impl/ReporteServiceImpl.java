package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.repository.MovimientoCajaRepository; // <-- NUEVO
import pe.edu.unasam.salesapp.repository.ReporteRepository;
import pe.edu.unasam.salesapp.repository.TurnoCajaRepository;
import pe.edu.unasam.salesapp.repository.VentaRepository;
import pe.edu.unasam.salesapp.services.ReporteService;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired private ReporteRepository reporteRepository;
    @Autowired private VentaRepository ventaRepository;
    @Autowired private TurnoCajaRepository turnoCajaRepository;
    @Autowired private MovimientoCajaRepository movimientoCajaRepository; // <-- INYECTADO

    @Override
    public Map<String, Object> generarDatosReporte(String periodo, String fechaInicio, String fechaFin) {
        LocalDate inicio;
        LocalDate fin = LocalDate.now();

        // 1. Lógica de Fechas
        if ("personalizado".equalsIgnoreCase(periodo) && fechaInicio != null && fechaFin != null && !fechaInicio.isEmpty() && !fechaFin.isEmpty()) {
            inicio = LocalDate.parse(fechaInicio);
            fin = LocalDate.parse(fechaFin);
        } else if ("diario".equalsIgnoreCase(periodo)) {
            inicio = LocalDate.now();
        } else if ("semanal".equalsIgnoreCase(periodo)) {
            inicio = LocalDate.now().with(DayOfWeek.MONDAY);
        } else {
            inicio = LocalDate.now().withDayOfMonth(1);
        }

        LocalDateTime inicioDT = inicio.atStartOfDay();
        LocalDateTime finDT = fin.atTime(LocalTime.MAX);

        Map<String, Object> datos = new HashMap<>();

        datos.put("textoPeriodo", determinarTextoPeriodo(periodo, inicio, fin));
        datos.put("filtroSeleccionado", periodo != null ? periodo : "mensual");

        // KPIs Generales
        BigDecimal ventas = reporteRepository.sumarVentasPorRango(inicio, fin);
        datos.put("ventasTotales", ventas != null ? ventas : BigDecimal.ZERO);

        Integer unidades = reporteRepository.sumarUnidadesPorRango(inicio, fin);
        datos.put("unidadesVendidas", unidades != null ? unidades : 0);

        Integer activos = reporteRepository.contarProductosActivos();
        datos.put("productosActivos", activos != null ? activos : 0);

        Integer alertas = reporteRepository.contarAlertas();
        datos.put("cantidadAlertas", alertas != null ? alertas : 0);
        datos.put("mostrarAlerta", alertas != null && alertas > 0);

        // Listas existentes
        datos.put("ventasPorCategoria", reporteRepository.ventasPorCategoria(inicio, fin));
        datos.put("tablaProductos", reporteRepository.tablaProductosPorRango(inicio, fin));

        calcularPorcentajesInventario(datos);

        // Rendimiento Cajas
        datos.put("rendimientoCajas", ventaRepository.reporteRendimientoPorCaja(inicioDT, finDT));

        // Rendimiento Turnos
        List<TurnoCaja> turnos = turnoCajaRepository.buscarTurnosPorRangoFechas(inicioDT, finDT);
        List<Map<String, Object>> listaTurnos = new ArrayList<>();

        for (TurnoCaja t : turnos) {
            Map<String, Object> mapTurno = new HashMap<>();
            mapTurno.put("idTurno", t.getIdTurnosCaja());
            String cajero = (t.getColaborador() != null)
                    ? t.getColaborador().getNombres() + " " + t.getColaborador().getApellidoPaterno()
                    : "Cajero Desconocido";
            mapTurno.put("cajero", cajero);
            mapTurno.put("fechaApertura", t.getFechaApertura());
            mapTurno.put("fechaCierre", t.getFechaCierre());
            mapTurno.put("montoInicial", t.getMontoInicial() != null ? t.getMontoInicial() : BigDecimal.ZERO);
            mapTurno.put("montoFinalSistema", t.getMontoFinalSistema() != null ? t.getMontoFinalSistema() : BigDecimal.ZERO);
            mapTurno.put("diferenciaArqueo", t.getDiferenciaArqueo() != null ? t.getDiferenciaArqueo() : BigDecimal.ZERO);
            mapTurno.put("estado", t.getFechaCierre() == null ? "Abierto" : "Cerrado");

            listaTurnos.add(mapTurno);
        }
        datos.put("rendimientoTurnos", listaTurnos);

        // =========================================================
        // NUEVO: PROCESAMIENTO DE MOVIMIENTOS DE CAJA
        // =========================================================
        List<MovimientoCaja> movimientos = movimientoCajaRepository.buscarMovimientosPorRango(inicioDT, finDT);
        BigDecimal totalIngresosExtra = BigDecimal.ZERO;
        BigDecimal totalEgresos = BigDecimal.ZERO;

        for (MovimientoCaja m : movimientos) {
            if ("INGRESO".equalsIgnoreCase(m.getTipoMovimiento())) {
                totalIngresosExtra = totalIngresosExtra.add(m.getMonto());
            } else if ("EGRESO".equalsIgnoreCase(m.getTipoMovimiento())) {
                totalEgresos = totalEgresos.add(m.getMonto());
            }
        }

        datos.put("listaMovimientos", movimientos);
        datos.put("totalIngresosExtra", totalIngresosExtra);
        datos.put("totalEgresos", totalEgresos);
        // =========================================================

        return datos;
    }

    private String determinarTextoPeriodo(String periodo, LocalDate inicio, LocalDate fin) {
        if ("personalizado".equals(periodo)) return inicio.toString() + " al " + fin.toString();
        if ("diario".equals(periodo)) return "El día de hoy";
        if ("semanal".equals(periodo)) return "Esta semana";
        return "Este mes";
    }

    private void calcularPorcentajesInventario(Map<String, Object> datos) {
        List<Object[]> distribucion = reporteRepository.distribucionInventario();
        double normal = 0, bajo = 0, agotado = 0;

        for (Object[] fila : distribucion) {
            String estado = (String) fila[0];
            double cantidad = ((Number) fila[1]).doubleValue();
            if ("Normal".equalsIgnoreCase(estado)) normal = cantidad;
            else if ("Bajo stock".equalsIgnoreCase(estado)) bajo = cantidad;
            else if ("Agotado".equalsIgnoreCase(estado)) agotado = cantidad;
        }

        double total = normal + bajo + agotado;
        if (total == 0) total = 1;
        double p1 = (normal / total) * 100;
        double p2 = (bajo / total) * 100;
        datos.put("pNormal", p1);
        datos.put("pBajo", p1 + p2);
    }
}