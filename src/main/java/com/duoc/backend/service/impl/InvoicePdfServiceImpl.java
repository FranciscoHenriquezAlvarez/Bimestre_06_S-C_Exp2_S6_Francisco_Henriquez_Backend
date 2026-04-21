package com.duoc.backend.service.impl;

import com.duoc.backend.model.Care;
import com.duoc.backend.model.Invoice;
import com.duoc.backend.model.Medication;
import com.duoc.backend.service.InvoicePdfService;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class InvoicePdfServiceImpl implements InvoicePdfService {

    @Override
    public byte[] generateInvoicePdf(Invoice invoice) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            com.itextpdf.kernel.pdf.PdfDocument pdfDocument = new com.itextpdf.kernel.pdf.PdfDocument(writer);
            Document document = new Document(pdfDocument);

            // El armado del PDF queda en un servicio dedicado para que el controlador solo orqueste la respuesta HTTP.
            Paragraph title = new Paragraph("Veterinaria Mi Mascota")
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                    .setFontSize(24)
                    .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("FACTURA N°: " + invoice.getId()));
            document.add(new Paragraph("Paciente: " + invoice.getPatientName()));
            document.add(new Paragraph("Dueno: " + invoice.getOwner()));
            document.add(new Paragraph("Fecha: " + invoice.getDate()));
            document.add(new Paragraph("Hora: " + invoice.getTime()));
            document.add(new Paragraph("\n"));

            Table table = new Table(2);
            table.setWidth(com.itextpdf.layout.properties.UnitValue.createPercentValue(100));
            table.addCell("Descripción");
            table.addCell("Costo");

            double subtotal = 0.0;
            if (invoice.getCares() != null) {
                for (Care care : invoice.getCares()) {
                    table.addCell(care.getName());
                    table.addCell("$" + String.format("%.2f", care.getCost()));
                    subtotal += care.getCost();
                }
            }
            if (invoice.getMedications() != null) {
                for (Medication medication : invoice.getMedications()) {
                    table.addCell(medication.getName());
                    table.addCell("$" + String.format("%.2f", medication.getCost()));
                    subtotal += medication.getCost();
                }
            }
            document.add(table);
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("SUBTOTAL: $" + String.format("%.2f", subtotal)));
            document.add(new Paragraph("TOTAL: $" + String.format("%.2f", invoice.getTotalCost())));
            document.add(new Paragraph("\n¡Gracias por confiar en nosotros!"));

            document.close();
            return out.toByteArray();
        }
    }
}
