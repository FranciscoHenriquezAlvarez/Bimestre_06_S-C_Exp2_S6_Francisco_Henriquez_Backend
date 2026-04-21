package com.duoc.backend.service;

public interface InvoiceEmailService {
    void sendInvoiceByEmail(String toEmail, byte[] pdfBytes, Long invoiceId) throws Exception;
}
