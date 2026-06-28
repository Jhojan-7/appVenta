package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.repository.ReporteRepository;
import pe.edu.unasam.salesapp.services.ReporteService;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private ReporteRepository reporteRepository;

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
            // Por defecto: Mensual
            inicio = LocalDate.now().withDayOfMonth(1);
        }

        // 2. Recopilación de Datos
        Map<String, Object> datos = new HashMap<>();

        datos.put("textoPeriodo", determinarTextoPeriodo(periodo, inicio, fin));
        datos.put("filtroSeleccionado", periodo != null ? periodo : "mensual");

        // KPIs (Asegurando que no devuelvan null si no hay datos)
        BigDecimal ventas = reporteRepository.sumarVentasPorRango(inicio, fin);
        datos.put("ventasTotales", ventas != null ? ventas : BigDecimal.ZERO);

        Integer unidades = reporteRepository.sumarUnidadesPorRango(inicio, fin);
        datos.put("unidadesVendidas", unidades != null ? unidades : 0);

        Integer activos = reporteRepository.contarProductosActivos();
        datos.put("productosActivos", activos != null ? activos : 0);

        Integer alertas = reporteRepository.contarAlertas();
        datos.put("cantidadAlertas", alertas != null ? alertas : 0);
        datos.put("mostrarAlerta", alertas != null && alertas > 0);

        // Listas
        datos.put("ventasPorCategoria", reporteRepository.ventasPorCategoria(inicio, fin));
        datos.put("tablaProductos", reporteRepository.tablaProductosPorRango(inicio, fin));

        calcularPorcentajesInventario(datos);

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