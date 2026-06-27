package pe.edu.unasam.salesapp.services;

import java.util.Map;

public interface ReporteService {
    Map<String, Object> generarDatosReporte(String periodo, String fechaInicio, String fechaFin);

}