package com.duoc.backend.service;

import com.duoc.backend.model.Invoice;

public interface InvoicePdfService {
    byte[] generateInvoicePdf(Invoice invoice) throws Exception;
}
