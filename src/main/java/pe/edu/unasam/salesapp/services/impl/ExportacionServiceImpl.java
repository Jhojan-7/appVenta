package pe.edu.unasam.salesapp.services.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodeldecsx.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.services.ExportacionService;
import pe.edu.unasam.salesapp.services.ReporteService;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class ExportacionServiceImpl implements ExportacionService {

    @Autowired
    private ReporteService reporteService;

    @Override
    @SuppressWarnings("unchecked")
    public byte[] generarReporteExcel(String periodo, String fechaInicio, String fechaFin) throws Exception {
        // 1. Obtenemos los mismos datos que se muestran en la vista HTML
        Map<String, Object> datos = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);
        List<Object[]> productos = (List<Object[]>) datos.get("tablaProductos");

        // 2. Creamos el archivo Excel en memoria
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reporte de Productos");

            // 3. Crear fila de cabeceras
            Row headerRow = sheet.createRow(0);
            String[] columnas = {"Producto", "Categoría", "Ventas (S/)", "Stock", "Estado"};

            // Estilo para la cabecera
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            // 4. Llenar los datos de los productos
            int rowIdx = 1;
            for (Object[] prod : productos) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(prod[0] != null ? prod[0].toString() : "");
                row.createCell(1).setCellValue(prod[1] != null ? prod[1].toString() : "");
                row.createCell(2).setCellValue(prod[2] != null ? Double.parseDouble(prod[2].toString()) : 0.0);
                row.createCell(3).setCellValue(prod[3] != null ? Integer.parseInt(prod[3].toString()) : 0);
                row.createCell(4).setCellValue(prod[4] != null ? prod[4].toString() : "");
            }

            // Ajustar ancho de columnas automáticamente
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 5. Convertir a arreglo de bytes
            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public byte[] generarReportePDF(String periodo, String fechaInicio, String fechaFin) throws Exception {
        Map<String, Object> datos = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);
        List<Object[]> productos = (List<Object[]>) datos.get("tablaProductos");
        String textoPeriodo = (String) datos.get("textoPeriodo");

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // 1. Crear el documento PDF tamaño A4
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            // 2. Agregar Título
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Reporte Novedades Cristian", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
            Paragraph subTitle = new Paragraph("Periodo: " + textoPeriodo, subTitleFont);
            subTitle.setAlignment(Element.ALIGN_CENTER);
            subTitle.setSpacingAfter(20);
            document.add(subTitle);

            // 3. Crear la Tabla en el PDF
            PdfPTable table = new PdfPTable(5); // 5 columnas
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 2f, 1.5f, 1f, 1.5f}); // Proporción de anchos

            String[] columnas = {"Producto", "Categoría", "Ventas", "Stock", "Estado"};
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            for (String col : columnas) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(new Color(240, 240, 240)); // Gris claro
                cell.setPadding(6);
                table.addCell(cell);
            }

            // 4. Llenar los datos
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            for (Object[] prod : productos) {
                table.addCell(new PdfPCell(new Phrase(prod[0] != null ? prod[0].toString() : "", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(prod[1] != null ? prod[1].toString() : "", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(prod[2] != null ? "S/ " + prod[2].toString() : "S/ 0.00", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(prod[3] != null ? prod[3].toString() : "0", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(prod[4] != null ? prod[4].toString() : "", bodyFont)));
            }

            document.add(table);
            document.close();

            return out.toByteArray();
        }
    }
}