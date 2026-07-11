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
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import pe.edu.unasam.salesapp.services.ExportacionService;
import pe.edu.unasam.salesapp.services.ReporteService;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ExportacionServiceImpl implements ExportacionService {

    @Autowired
    private ReporteService reporteService;

    // Formateador global para las fechas
    private final DateTimeFormatter formateadorFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    @SuppressWarnings("unchecked")
    public byte[] generarReporteExcel(String periodo, String fechaInicio, String fechaFin) throws Exception {
        Map<String, Object> datos = reporteService.generarDatosReporte(periodo, fechaInicio, fechaFin);

        // 1. Extracción de Listas
        List<Object[]> productos = (List<Object[]>) datos.get("tablaProductos");
        List<Object[]> cajas = (List<Object[]>) datos.get("rendimientoCajas");
        List<Map<String, Object>> turnos = (List<Map<String, Object>>) datos.get("rendimientoTurnos");
        List<MovimientoCaja> movimientos = (List<MovimientoCaja>) datos.get("listaMovimientos");

        // 2. Extracción de KPIs
        String textoPeriodo = datos.get("textoPeriodo") != null ? datos.get("textoPeriodo").toString() : "Periodo actual";
        String totalVentas = datos.get("ventasTotales") != null ? datos.get("ventasTotales").toString() : "0.00";
        String unidades = datos.get("unidadesVendidas") != null ? datos.get("unidadesVendidas").toString() : "0";
        String activos = datos.get("productosActivos") != null ? datos.get("productosActivos").toString() : "0";
        String alertas = datos.get("cantidadAlertas") != null ? datos.get("cantidadAlertas").toString() : "0";
        String totalIngresos = datos.get("totalIngresosExtra") != null ? datos.get("totalIngresosExtra").toString() : "0.00";
        String totalEgresos = datos.get("totalEgresos") != null ? datos.get("totalEgresos").toString() : "0.00";

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reporte Gerencial");

            // --- ESTILOS EXCEL ---
            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle sectionTitleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font secTitleFont = workbook.createFont();
            secTitleFont.setBold(true);
            secTitleFont.setFontHeightInPoints((short) 12);
            secTitleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            sectionTitleStyle.setFont(secTitleFont);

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

            // --- SECCIÓN 1: CABECERA ---
            Row rowTitle = sheet.createRow(0);
            Cell cellTitle = rowTitle.createCell(0);
            cellTitle.setCellValue("REPORTE DE VENTAS E INVENTARIO - NOVEDADES CRISTIAN");
            cellTitle.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            sheet.createRow(1).createCell(0).setCellValue("Periodo: " + textoPeriodo);

            // --- SECCIÓN 2: KPIs GENERALES ---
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

            // Variable dinámica para manejar las filas de Excel
            int currentRow = 7;

            // --- SECCIÓN 3: RENDIMIENTO POR CAJAS ---
            Row tCajasTitle = sheet.createRow(currentRow++);
            tCajasTitle.createCell(0).setCellValue("RENDIMIENTO POR TIENDA / CAJAS");
            tCajasTitle.getCell(0).setCellStyle(sectionTitleStyle);

            Row tCajasHeader = sheet.createRow(currentRow++);
            String[] colCajas = {"Caja", "Transacciones", "Total Recaudado (S/)"};
            for (int i = 0; i < colCajas.length; i++) {
                Cell cell = tCajasHeader.createCell(i);
                cell.setCellValue(colCajas[i]);
                cell.setCellStyle(headerStyle);
            }
            if (cajas != null) {
                for (Object[] c : cajas) {
                    Row row = sheet.createRow(currentRow++);
                    row.createCell(0).setCellValue(c[0] != null ? c[0].toString() : "");
                    row.createCell(1).setCellValue(c[1] != null ? Integer.parseInt(c[1].toString()) : 0);
                    row.createCell(2).setCellValue(c[2] != null ? Double.parseDouble(c[2].toString()) : 0.0);
                }
            }
            currentRow += 2;

            // --- SECCIÓN 4: RENDIMIENTO POR TURNOS ---
            Row tTurnosTitle = sheet.createRow(currentRow++);
            tTurnosTitle.createCell(0).setCellValue("RENDIMIENTO DETALLADO POR TURNOS");
            tTurnosTitle.getCell(0).setCellStyle(sectionTitleStyle);

            Row tTurnosHeader = sheet.createRow(currentRow++);
            String[] colTurnos = {"ID Turno", "Cajero", "Apertura", "Cierre", "Monto Inicial", "Recaudado", "Descuadre", "Estado"};
            for (int i = 0; i < colTurnos.length; i++) {
                Cell cell = tTurnosHeader.createCell(i);
                cell.setCellValue(colTurnos[i]);
                cell.setCellStyle(headerStyle);
            }
            if (turnos != null) {
                for (Map<String, Object> t : turnos) {
                    Row row = sheet.createRow(currentRow++);
                    row.createCell(0).setCellValue(t.get("idTurno") != null ? "T-" + t.get("idTurno").toString() : "");
                    row.createCell(1).setCellValue(t.get("cajero") != null ? t.get("cajero").toString() : "");

                    LocalDateTime fApertura = (LocalDateTime) t.get("fechaApertura");
                    row.createCell(2).setCellValue(fApertura != null ? fApertura.format(formateadorFecha) : "");

                    LocalDateTime fCierre = (LocalDateTime) t.get("fechaCierre");
                    row.createCell(3).setCellValue(fCierre != null ? fCierre.format(formateadorFecha) : "---");

                    row.createCell(4).setCellValue(t.get("montoInicial") != null ? Double.parseDouble(t.get("montoInicial").toString()) : 0.0);
                    row.createCell(5).setCellValue(t.get("montoFinalSistema") != null ? Double.parseDouble(t.get("montoFinalSistema").toString()) : 0.0);
                    row.createCell(6).setCellValue(t.get("diferenciaArqueo") != null ? Double.parseDouble(t.get("diferenciaArqueo").toString()) : 0.0);
                    row.createCell(7).setCellValue(t.get("estado") != null ? t.get("estado").toString() : "");
                }
            }
            currentRow += 2;

            // --- SECCIÓN 5: MOVIMIENTOS DE CAJA ---
            Row tMovTitle = sheet.createRow(currentRow++);
            tMovTitle.createCell(0).setCellValue("MOVIMIENTOS DE CAJA (INGRESOS EXTRA Y EGRESOS)");
            tMovTitle.getCell(0).setCellStyle(sectionTitleStyle);

            Row subKpiMov = sheet.createRow(currentRow++);
            subKpiMov.createCell(0).setCellValue("Ingresos Extra: S/ " + totalIngresos);
            subKpiMov.createCell(2).setCellValue("Egresos (Salidas): S/ " + totalEgresos);

            Row tMovHeader = sheet.createRow(currentRow++);
            String[] colMovs = {"Fecha", "Tipo", "Monto (S/)", "Motivo", "ID Turno"};
            for (int i = 0; i < colMovs.length; i++) {
                Cell cell = tMovHeader.createCell(i);
                cell.setCellValue(colMovs[i]);
                cell.setCellStyle(headerStyle);
            }
            if (movimientos != null) {
                for (MovimientoCaja m : movimientos) {
                    Row row = sheet.createRow(currentRow++);
                    row.createCell(0).setCellValue(m.getFecha() != null ? m.getFecha().format(formateadorFecha) : "");
                    row.createCell(1).setCellValue(m.getTipoMovimiento());
                    row.createCell(2).setCellValue(m.getMonto() != null ? m.getMonto().doubleValue() : 0.0);
                    row.createCell(3).setCellValue(m.getMotivoDescripcion());
                    row.createCell(4).setCellValue(m.getTurnoCaja() != null ? "T-" + m.getTurnoCaja().getIdTurnosCaja() : "");
                }
            }
            currentRow += 2;

            // --- SECCIÓN 6: ROTACIÓN DE INVENTARIO ---
            Row tProdTitle = sheet.createRow(currentRow++);
            tProdTitle.createCell(0).setCellValue("ROTACIÓN DE INVENTARIO (PRODUCTOS VENDIDOS)");
            tProdTitle.getCell(0).setCellStyle(sectionTitleStyle);

            Row tProdHeader = sheet.createRow(currentRow++);
            String[] colProds = {"Producto", "Categoría", "Ventas (S/)", "Stock", "Estado"};
            for (int i = 0; i < colProds.length; i++) {
                Cell cell = tProdHeader.createCell(i);
                cell.setCellValue(colProds[i]);
                cell.setCellStyle(headerStyle);
            }
            if (productos != null) {
                for (Object[] prod : productos) {
                    Row row = sheet.createRow(currentRow++);
                    row.createCell(0).setCellValue(prod[0] != null ? prod[0].toString() : "");
                    row.createCell(1).setCellValue(prod[1] != null ? prod[1].toString() : "");
                    row.createCell(2).setCellValue(prod[2] != null ? Double.parseDouble(prod[2].toString()) : 0.0);
                    row.createCell(3).setCellValue(prod[3] != null ? Integer.parseInt(prod[3].toString()) : 0);
                    row.createCell(4).setCellValue(prod[4] != null ? prod[4].toString() : "");
                }
            }

            // Autoajustar las columnas principales
            for (int i = 0; i <= 7; i++) {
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
        List<Object[]> cajas = (List<Object[]>) datos.get("rendimientoCajas");
        List<Map<String, Object>> turnos = (List<Map<String, Object>>) datos.get("rendimientoTurnos");
        List<MovimientoCaja> movimientos = (List<MovimientoCaja>) datos.get("listaMovimientos");

        String textoPeriodo = datos.get("textoPeriodo") != null ? datos.get("textoPeriodo").toString() : "Periodo actual";
        String totalVentas = datos.get("ventasTotales") != null ? datos.get("ventasTotales").toString() : "0.00";
        String unidades = datos.get("unidadesVendidas") != null ? datos.get("unidadesVendidas").toString() : "0";
        String activos = datos.get("productosActivos") != null ? datos.get("productosActivos").toString() : "0";
        String alertas = datos.get("cantidadAlertas") != null ? datos.get("cantidadAlertas").toString() : "0";
        String totalIngresos = datos.get("totalIngresosExtra") != null ? datos.get("totalIngresosExtra").toString() : "0.00";
        String totalEgresos = datos.get("totalEgresos") != null ? datos.get("totalEgresos").toString() : "0.00";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // Se usa A4 en formato horizontal (Rotate) para que quepan las tablas largas
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            // --- FUENTES ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.decode("#1e293b"));
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.decode("#2980b9"));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            // --- TÍTULOS ---
            Paragraph title = new Paragraph("Reporte Novedades Cristian", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subTitle = new Paragraph("Periodo: " + textoPeriodo, subTitleFont);
            subTitle.setAlignment(Element.ALIGN_CENTER);
            subTitle.setSpacingAfter(15);
            document.add(subTitle);

            // --- 1. CUADRO DE RESUMEN (KPIs) ---
            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(20);

            String[] kpiHeaders = {"VENTAS", "UNIDADES", "ACTIVOS", "ALERTAS"};
            String[] kpiValues = {"S/ " + totalVentas, unidades, activos, alertas};
            Color[] kpiColors = {Color.decode("#3498db"), Color.decode("#2ecc71"), Color.decode("#9b59b6"), Color.decode("#e67e22")};

            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(kpiHeaders[i], FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
                cell.setBackgroundColor(kpiColors[i]);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(8);
                kpiTable.addCell(cell);
            }
            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(kpiValues[i], FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(10);
                kpiTable.addCell(cell);
            }
            document.add(kpiTable);

            // --- 2. RENDIMIENTO POR CAJAS ---
            Paragraph tCaja = new Paragraph("Rendimiento por Tienda / Cajas", sectionFont);
            tCaja.setSpacingAfter(10);
            document.add(tCaja);

            PdfPTable tableCajas = new PdfPTable(3);
            tableCajas.setWidthPercentage(60);
            tableCajas.setHorizontalAlignment(Element.ALIGN_LEFT);
            tableCajas.setSpacingAfter(20);

            String[] colCajas = {"Caja", "Transacciones", "Total Recaudado"};
            for (String col : colCajas) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(Color.decode("#34495e"));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                tableCajas.addCell(cell);
            }
            if (cajas != null) {
                for (Object[] c : cajas) {
                    tableCajas.addCell(new PdfPCell(new Phrase(c[0] != null ? c[0].toString() : "", bodyFont)));
                    PdfPCell countCell = new PdfPCell(new Phrase(c[1] != null ? c[1].toString() : "0", bodyFont));
                    countCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tableCajas.addCell(countCell);
                    PdfPCell amtCell = new PdfPCell(new Phrase(c[2] != null ? "S/ " + c[2].toString() : "S/ 0.00", bodyFont));
                    amtCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    tableCajas.addCell(amtCell);
                }
            }
            document.add(tableCajas);

            // --- 3. RENDIMIENTO POR TURNOS ---
            Paragraph tTurnos = new Paragraph("Rendimiento Detallado por Turnos", sectionFont);
            tTurnos.setSpacingAfter(10);
            document.add(tTurnos);

            PdfPTable tableTurnos = new PdfPTable(8);
            tableTurnos.setWidthPercentage(100);
            tableTurnos.setWidths(new float[]{1f, 2.5f, 1.8f, 1.8f, 1.5f, 1.5f, 1.5f, 1.2f});
            tableTurnos.setSpacingAfter(20);

            String[] colTurnos = {"Turno", "Cajero", "Apertura", "Cierre", "Inicial", "Recaudado", "Descuadre", "Estado"};
            for (String col : colTurnos) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(Color.decode("#34495e"));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                tableTurnos.addCell(cell);
            }
            if (turnos != null) {
                for (Map<String, Object> t : turnos) {
                    tableTurnos.addCell(new PdfPCell(new Phrase(t.get("idTurno") != null ? "T-" + t.get("idTurno").toString() : "", bodyFont)));
                    tableTurnos.addCell(new PdfPCell(new Phrase(t.get("cajero") != null ? t.get("cajero").toString() : "", bodyFont)));

                    LocalDateTime fA = (LocalDateTime) t.get("fechaApertura");
                    tableTurnos.addCell(new PdfPCell(new Phrase(fA != null ? fA.format(formateadorFecha) : "", bodyFont)));

                    LocalDateTime fC = (LocalDateTime) t.get("fechaCierre");
                    tableTurnos.addCell(new PdfPCell(new Phrase(fC != null ? fC.format(formateadorFecha) : "---", bodyFont)));

                    tableTurnos.addCell(new PdfPCell(new Phrase("S/ " + (t.get("montoInicial") != null ? t.get("montoInicial").toString() : "0.00"), bodyFont)));
                    tableTurnos.addCell(new PdfPCell(new Phrase("S/ " + (t.get("montoFinalSistema") != null ? t.get("montoFinalSistema").toString() : "0.00"), bodyFont)));
                    tableTurnos.addCell(new PdfPCell(new Phrase("S/ " + (t.get("diferenciaArqueo") != null ? t.get("diferenciaArqueo").toString() : "0.00"), bodyFont)));
                    tableTurnos.addCell(new PdfPCell(new Phrase(t.get("estado") != null ? t.get("estado").toString() : "", bodyFont)));
                }
            }
            document.add(tableTurnos);

            // --- 4. MOVIMIENTOS DE CAJA ---
            Paragraph tMovs = new Paragraph("Movimientos de Caja (Ingresos Extra y Egresos)", sectionFont);
            document.add(tMovs);

            Paragraph subKpiMovs = new Paragraph("Total Ingresos Extra: S/ " + totalIngresos + "   |   Total Egresos: S/ " + totalEgresos, subTitleFont);
            subKpiMovs.setSpacingAfter(10);
            document.add(subKpiMovs);

            PdfPTable tableMovs = new PdfPTable(5);
            tableMovs.setWidthPercentage(100);
            tableMovs.setWidths(new float[]{1.5f, 1f, 1f, 3.5f, 1f});
            tableMovs.setSpacingAfter(20);

            String[] colMovs = {"Fecha", "Tipo", "Monto", "Motivo / Descripción", "Turno"};
            for (String col : colMovs) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(Color.decode("#34495e"));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                tableMovs.addCell(cell);
            }
            if (movimientos != null) {
                for (MovimientoCaja m : movimientos) {
                    tableMovs.addCell(new PdfPCell(new Phrase(m.getFecha() != null ? m.getFecha().format(formateadorFecha) : "", bodyFont)));
                    tableMovs.addCell(new PdfPCell(new Phrase(m.getTipoMovimiento(), bodyFont)));
                    tableMovs.addCell(new PdfPCell(new Phrase("S/ " + (m.getMonto() != null ? m.getMonto().toString() : "0.00"), bodyFont)));
                    tableMovs.addCell(new PdfPCell(new Phrase(m.getMotivoDescripcion(), bodyFont)));
                    tableMovs.addCell(new PdfPCell(new Phrase(m.getTurnoCaja() != null ? "T-" + m.getTurnoCaja().getIdTurnosCaja() : "", bodyFont)));
                }
            }
            document.add(tableMovs);

            // --- 5. ROTACIÓN DE INVENTARIO ---
            Paragraph tProds = new Paragraph("Rotación de Inventario (Productos Vendidos)", sectionFont);
            tProds.setSpacingAfter(10);
            document.add(tProds);

            PdfPTable tableProds = new PdfPTable(5);
            tableProds.setWidthPercentage(100);
            tableProds.setWidths(new float[]{3f, 2f, 1.5f, 1f, 1.5f});

            String[] colProds = {"Producto", "Categoría", "Ventas", "Stock", "Estado"};
            for (String col : colProds) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(Color.decode("#34495e"));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                tableProds.addCell(cell);
            }
            if (productos != null) {
                for (Object[] prod : productos) {
                    tableProds.addCell(new PdfPCell(new Phrase(prod[0] != null ? prod[0].toString() : "", bodyFont)));
                    tableProds.addCell(new PdfPCell(new Phrase(prod[1] != null ? prod[1].toString() : "", bodyFont)));

                    PdfPCell salesCell = new PdfPCell(new Phrase(prod[2] != null ? "S/ " + prod[2].toString() : "S/ 0.00", bodyFont));
                    salesCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    tableProds.addCell(salesCell);

                    PdfPCell stockCell = new PdfPCell(new Phrase(prod[3] != null ? prod[3].toString() : "0", bodyFont));
                    stockCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tableProds.addCell(stockCell);

                    PdfPCell statusCell = new PdfPCell(new Phrase(prod[4] != null ? prod[4].toString() : "", bodyFont));
                    statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tableProds.addCell(statusCell);
                }
            }
            document.add(tableProds);

            document.close();
            return out.toByteArray();
        }
    }
}