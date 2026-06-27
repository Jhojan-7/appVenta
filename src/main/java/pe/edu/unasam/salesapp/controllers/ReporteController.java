package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.unasam.salesapp.services.ExportacionService;
import pe.edu.unasam.salesapp.services.ReporteService;

import java.util.Map;

@Controller
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @Autowired
    private ExportacionService exportacionService; // Inyectamos el nuevo servicio

    // --- RUTA 1: Muestra la pantalla HTML normal ---
    @GetMapping("/reportes")
    public String mostrarReportes(
            @RequestParam(required = false, defaultValue = "mensual") String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model) {

        Map<String, Object> datosReporte = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);
        model.addAllAttributes(datosReporte);
        return "reportes";
    }

    // --- RUTA 2: Descargar el Excel ---
    @GetMapping("/reportes/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel(
            @RequestParam(required = false, defaultValue = "mensual") String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        try {
            byte[] excelContent = exportacionService.generarReporteExcel(periodo, fechaInicio, fechaFin);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Reporte_Tienda_Cristian.xlsx");
            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // --- RUTA 3: Descargar el PDF ---
    @GetMapping("/reportes/exportar/pdf")
    public ResponseEntity<byte[]> exportarPdf(
            @RequestParam(required = false, defaultValue = "mensual") String periodo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        try {
            byte[] pdfContent = exportacionService.generarReportePDF(periodo, fechaInicio, fechaFin);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/pdf"));
            headers.setContentDispositionFormData("attachment", "Reporte_Tienda_Cristian.pdf");
            return new ResponseEntity<>(pdfContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}