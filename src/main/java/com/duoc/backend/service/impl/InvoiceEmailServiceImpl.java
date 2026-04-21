package com.duoc.backend.service.impl;

import com.duoc.backend.service.InvoiceEmailService;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class InvoiceEmailServiceImpl implements InvoiceEmailService {

    private final JavaMailSender mailSender;

    public InvoiceEmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendInvoiceByEmail(String toEmail, byte[] pdfBytes, Long invoiceId) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        // El correo se separa del servicio principal para aislar la integracion SMTP y el adjunto PDF.
        helper.setTo(toEmail);
        helper.setSubject("Factura Veterinaria Mi Mascota - N° " + invoiceId);
        helper.setText(
                "Estimado cliente, adjunto encontrara su factura correspondiente a la atencion de su mascota.\n\nGracias por preferirnos.");

        helper.addAttachment("factura_" + invoiceId + ".pdf", new ByteArrayResource(pdfBytes));

        mailSender.send(message);
    }
}
