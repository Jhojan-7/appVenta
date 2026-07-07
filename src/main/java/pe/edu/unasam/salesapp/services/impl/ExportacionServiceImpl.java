package pe.edu.unasam.salesapp.services.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.util.CellRangeAddress;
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
        Map<String, Object> datos = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);
        List<Object[]> productos = (List<Object[]>) datos.get("tablaProductos");

        // Extraemos los KPIs usando las llaves EXACTAS de tu archivo HTML
        String textoPeriodo = datos.get("textoPeriodo") != null ? datos.get("textoPeriodo").toString() : "Periodo actual";
        String totalVentas = datos.get("ventasTotales") != null ? datos.get("ventasTotales").toString() : "0.00";
        String unidades = datos.get("unidadesVendidas") != null ? datos.get("unidadesVendidas").toString() : "0";
        String activos = datos.get("productosActivos") != null ? datos.get("productosActivos").toString() : "0";
        String alertas = datos.get("cantidadAlertas") != null ? datos.get("cantidadAlertas").toString() : "0";

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reporte Gerencial");

            // --- ESTILOS EXCEL ---
            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle kpiHeaderStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font kpiFont = workbook.createFont();
            kpiFont.setBold(true);
            kpiFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            kpiHeaderStyle.setFont(kpiFont);
            kpiHeaderStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            kpiHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            kpiHeaderStyle.setBorderBottom(BorderStyle.THIN);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // --- SECCIÓN 1: TÍTULOS ---
            Row rowTitle = sheet.createRow(0);
            Cell cellTitle = rowTitle.createCell(0);
            cellTitle.setCellValue("REPORTE DE VENTAS E INVENTARIO - NOVEDADES CRISTIAN");
            cellTitle.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            Row rowPeriodo = sheet.createRow(1);
            Cell cellPeriodo = rowPeriodo.createCell(0);
            cellPeriodo.setCellValue("Periodo: " + textoPeriodo);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 4));

            // --- SECCIÓN 2: KPIs (Tarjetas de Resumen) ---
            Row kpiRow1 = sheet.createRow(3);
            kpiRow1.createCell(0).setCellValue("TOTAL VENTAS:");
            kpiRow1.getCell(0).setCellStyle(kpiHeaderStyle);
            kpiRow1.createCell(1).setCellValue("S/ " + totalVentas);

            kpiRow1.createCell(3).setCellValue("UNIDADES VENDIDAS:");
            kpiRow1.getCell(3).setCellStyle(kpiHeaderStyle);
            kpiRow1.createCell(4).setCellValue(unidades);

            Row kpiRow2 = sheet.createRow(4);
            kpiRow2.createCell(0).setCellValue("PRODUCTOS ACTIVOS:");
            kpiRow2.getCell(0).setCellStyle(kpiHeaderStyle);
            kpiRow2.createCell(1).setCellValue(activos);

            kpiRow2.createCell(3).setCellValue("ALERTAS DE STOCK:");
            kpiRow2.getCell(3).setCellStyle(kpiHeaderStyle);
            kpiRow2.createCell(4).setCellValue(alertas + " productos");

            // --- SECCIÓN 3: TABLA DE PRODUCTOS ---
            Row headerRow = sheet.createRow(7);
            String[] columnas = {"Producto", "Categoría", "Ventas (S/)", "Stock", "Estado"};

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 8;
            for (Object[] prod : productos) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(prod[0] != null ? prod[0].toString() : "");
                row.createCell(1).setCellValue(prod[1] != null ? prod[1].toString() : "");
                row.createCell(2).setCellValue(prod[2] != null ? Double.parseDouble(prod[2].toString()) : 0.0);
                row.createCell(3).setCellValue(prod[3] != null ? Integer.parseInt(prod[3].toString()) : 0);
                row.createCell(4).setCellValue(prod[4] != null ? prod[4].toString() : "");
            }

            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public byte[] generarReportePDF(String periodo, String fechaInicio, String fechaFin) throws Exception {
        Map<String, Object> datos = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);
        List<Object[]> productos = (List<Object[]>) datos.get("tablaProductos");

        // Extraemos los KPIs usando las llaves EXACTAS de tu archivo HTML
        String textoPeriodo = datos.get("textoPeriodo") != null ? datos.get("textoPeriodo").toString() : "Periodo actual";
        String totalVentas = datos.get("ventasTotales") != null ? datos.get("ventasTotales").toString() : "0.00";
        String unidades = datos.get("unidadesVendidas") != null ? datos.get("unidadesVendidas").toString() : "0";
        String activos = datos.get("productosActivos") != null ? datos.get("productosActivos").toString() : "0";
        String alertas = datos.get("cantidadAlertas") != null ? datos.get("cantidadAlertas").toString() : "0";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            // --- TÍTULOS ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.decode("#1e293b"));
            Paragraph title = new Paragraph("Reporte Novedades Cristian", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
            Paragraph subTitle = new Paragraph("Periodo: " + textoPeriodo, subTitleFont);
            subTitle.setAlignment(Element.ALIGN_CENTER);
            subTitle.setSpacingAfter(15);
            document.add(subTitle);

            // --- CUADRO DE RESUMEN (KPIs) ---
            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(20);
            kpiTable.setWidths(new float[]{1f, 1f, 1f, 1f});

            Font kpiTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font kpiValueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);

            String[] kpiHeaders = {"VENTAS", "UNIDADES", "ACTIVOS", "ALERTAS"};
            String[] kpiValues = {"S/ " + totalVentas, unidades, activos, alertas};
            Color[] kpiColors = {Color.decode("#3498db"), Color.decode("#2ecc71"), Color.decode("#9b59b6"), Color.decode("#e67e22")};

            // Dibujar cabeceras de los cuadros
            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(kpiHeaders[i], kpiTitleFont));
                cell.setBackgroundColor(kpiColors[i]);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(8);
                kpiTable.addCell(cell);
            }
            // Dibujar valores de los cuadros
            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(kpiValues[i], kpiValueFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(10);
                kpiTable.addCell(cell);
            }
            document.add(kpiTable);

            // --- TABLA DE PRODUCTOS ---
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 2f, 1.5f, 1f, 1.5f});

            String[] columnas = {"Producto", "Categoría", "Ventas", "Stock", "Estado"};
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);

            for (String col : columnas) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(Color.decode("#334155"));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(8);
                table.addCell(cell);
            }

            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            for (Object[] prod : productos) {
                table.addCell(new PdfPCell(new Phrase(prod[0] != null ? prod[0].toString() : "", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(prod[1] != null ? prod[1].toString() : "", bodyFont)));

                PdfPCell salesCell = new PdfPCell(new Phrase(prod[2] != null ? "S/ " + prod[2].toString() : "S/ 0.00", bodyFont));
                salesCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                table.addCell(salesCell);

                PdfPCell stockCell = new PdfPCell(new Phrase(prod[3] != null ? prod[3].toString() : "0", bodyFont));
                stockCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(stockCell);

                PdfPCell statusCell = new PdfPCell(new Phrase(prod[4] != null ? prod[4].toString() : "", bodyFont));
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(statusCell);
            }

            document.add(table);
            document.close();

            return out.toByteArray();
        }
    }
}