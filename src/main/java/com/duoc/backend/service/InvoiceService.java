package com.duoc.backend.service;

import com.duoc.backend.dto.request.InvoiceFromAppointmentRequest;
import com.duoc.backend.model.Invoice;
import com.duoc.backend.model.User;

import java.util.List;

public interface InvoiceService {
    List<Invoice> getAllInvoices();
    Invoice getInvoiceById(Long id);
    List<Invoice> getInvoicesByAppointmentId(Long appointmentId);
    Invoice createInvoiceFromAppointment(Long appointmentId, InvoiceFromAppointmentRequest request, User currentUser);
    boolean canAccessInvoice(Invoice invoice, User currentUser);
    void deleteInvoice(Long id);
}
