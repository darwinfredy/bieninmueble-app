package com.bieninmueble.app.service;

import com.bieninmueble.app.model.Inmueble;
import java.awt.Color;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class PdfExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    public byte[] exportToPdf(List<Inmueble> inmuebles) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate()); // Orientación horizontal
            PdfWriter.getInstance(document, out);
            document.open();

            // Título
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(0, 0, 0));
            Paragraph title = new Paragraph("Reporte de Inmuebles", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Crear tabla con 9 columnas
            PdfPTable table = new PdfPTable(9);
            table.setWidthPercentage(100);
            
            // Definir anchos de columnas
            float[] columnWidths = {1f, 3f, 2f, 2f, 3f, 2f, 2f, 1.5f, 2f};
            table.setWidths(columnWidths);

            // Fuente para encabezados
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(255, 255, 255));
            
            // Encabezados
            String[] headers = {"ID", "Descripción", "Ciudad", "Departamento", "Bien Inmueble", 
                               "Avalúo", "Oferta Mínima", "Tipo", "Fecha"};
            
            for (String header : headers) {
                PdfPCell headerCell = new PdfPCell(new Phrase(header, headerFont));
                headerCell.setBackgroundColor(new Color(70, 130, 180)); // Azul
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                headerCell.setPadding(8);
                table.addCell(headerCell);
            }

            // Fuente para datos
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(0, 0, 0));
            Font smallDataFont = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(0, 0, 0));

            // Datos
            for (Inmueble inmueble : inmuebles) {
                // ID
                PdfPCell idCell = new PdfPCell(new Phrase(String.valueOf(inmueble.getId()), dataFont));
                idCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                idCell.setPadding(5);
                table.addCell(idCell);
                
                // Descripción (truncada si es muy larga)
                String descripcion = inmueble.getDescripcion();
                if (descripcion.length() > 50) {
                    descripcion = descripcion.substring(0, 47) + "...";
                }
                PdfPCell descCell = new PdfPCell(new Phrase(descripcion, smallDataFont));
                descCell.setPadding(5);
                table.addCell(descCell);
                
                // Ciudad
                PdfPCell ciudadCell = new PdfPCell(new Phrase(inmueble.getCiudad(), dataFont));
                ciudadCell.setPadding(5);
                table.addCell(ciudadCell);
                
                // Departamento
                PdfPCell deptoCell = new PdfPCell(new Phrase(inmueble.getDepartamento(), dataFont));
                deptoCell.setPadding(5);
                table.addCell(deptoCell);
                
                // Bien Inmueble (truncado si es muy largo)
                String bienInmueble = inmueble.getBieninmueble();
                if (bienInmueble.length() > 40) {
                    bienInmueble = bienInmueble.substring(0, 37) + "...";
                }
                PdfPCell bienCell = new PdfPCell(new Phrase(bienInmueble, smallDataFont));
                bienCell.setPadding(5);
                table.addCell(bienCell);
                
                // Avalúo
                PdfPCell avaluoCell = new PdfPCell(new Phrase(CURRENCY_FORMAT.format(inmueble.getAvaluo()), smallDataFont));
                avaluoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                avaluoCell.setPadding(5);
                table.addCell(avaluoCell);
                
                // Oferta Mínima
                PdfPCell ofertaCell = new PdfPCell(new Phrase(CURRENCY_FORMAT.format(inmueble.getOfertaminima()), smallDataFont));
                ofertaCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                ofertaCell.setPadding(5);
                table.addCell(ofertaCell);
                
                // Tipo
                PdfPCell tipoCell = new PdfPCell(new Phrase(inmueble.isBienmueble() ? "Mueble" : "Inmueble", dataFont));
                tipoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                tipoCell.setPadding(5);
                table.addCell(tipoCell);
                
                // Fecha
                PdfPCell fechaCell = new PdfPCell(new Phrase(inmueble.getFechadecitacion().format(DATE_FORMATTER), dataFont));
                fechaCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                fechaCell.setPadding(5);
                table.addCell(fechaCell);
            }

            document.add(table);
            document.close();

            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IOException("Error generando PDF: " + e.getMessage(), e);
        }
    }
}
