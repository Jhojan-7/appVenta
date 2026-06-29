package pe.edu.unasam.salesapp.services;

public interface ExportacionService {

    // Método para generar el Excel (devuelve un arreglo de bytes que enviaremos al navegador)
    byte[] generarReporteExcel(String periodo, String fechaInicio, String fechaFin) throws Exception;

    // Método para generar el PDF
    byte[] generarReportePDF(String periodo, String fechaInicio, String fechaFin) throws Exception;
}