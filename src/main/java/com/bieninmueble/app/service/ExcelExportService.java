package com.bieninmueble.app.service;

import com.bieninmueble.app.model.Inmueble;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] exportToExcel(List<Inmueble> inmuebles) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Inmuebles");

            // Crear estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Crear estilo para números
            CellStyle currencyStyle = workbook.createCellStyle();
            DataFormat format = workbook.createDataFormat();
            currencyStyle.setDataFormat(format.getFormat("$#,##0"));

            // Crear encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Descripción", "Ciudad", "Departamento", "Bien Inmueble", 
                               "Avalúo", "Oferta Mínima", "Tipo", "Fecha Citación"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Llenar datos
            int rowNum = 1;
            for (Inmueble inmueble : inmuebles) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(inmueble.getId());
                row.createCell(1).setCellValue(inmueble.getDescripcion());
                row.createCell(2).setCellValue(inmueble.getCiudad());
                row.createCell(3).setCellValue(inmueble.getDepartamento());
                row.createCell(4).setCellValue(inmueble.getBieninmueble());
                
                Cell avaluoCell = row.createCell(5);
                avaluoCell.setCellValue(inmueble.getAvaluo().doubleValue());
                avaluoCell.setCellStyle(currencyStyle);
                
                Cell ofertaCell = row.createCell(6);
                ofertaCell.setCellValue(inmueble.getOfertaminima().doubleValue());
                ofertaCell.setCellStyle(currencyStyle);
                
                row.createCell(7).setCellValue(inmueble.isBienmueble() ? "Mueble" : "Inmueble");
                row.createCell(8).setCellValue(inmueble.getFechadecitacion().format(DATE_FORMATTER));
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
