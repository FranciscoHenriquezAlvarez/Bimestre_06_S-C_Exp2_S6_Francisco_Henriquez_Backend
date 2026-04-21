package com.duoc.backend.controller;

import com.duoc.backend.dto.request.InvoiceFromAppointmentRequest;
import com.duoc.backend.dto.response.InvoiceResponse;
import com.duoc.backend.exception.BusinessRuleException;
import com.duoc.backend.model.Invoice;
import com.duoc.backend.model.User;
import com.duoc.backend.repository.UserRepository;
import com.duoc.backend.service.InvoiceEmailService;
import com.duoc.backend.service.InvoicePdfService;
import com.duoc.backend.service.InvoiceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;
    private final InvoiceEmailService invoiceEmailService;
    private final UserRepository userRepository;

    public InvoiceController(InvoiceService invoiceService,
                             InvoicePdfService invoicePdfService,
                             InvoiceEmailService invoiceEmailService,
                             UserRepository userRepository) {
        this.invoiceService = invoiceService;
        this.invoicePdfService = invoicePdfService;
        this.invoiceEmailService = invoiceEmailService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceService.getAllInvoices().stream()
                .map(InvoiceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public InvoiceResponse getInvoiceById(@PathVariable Long id) {
        return InvoiceResponse.fromEntity(invoiceService.getInvoiceById(id));
    }

    @GetMapping("/appointment/{appointmentId}")
    public List<InvoiceResponse> getInvoicesByAppointment(@PathVariable Long appointmentId) {
        return invoiceService.getInvoicesByAppointmentId(appointmentId).stream()
                .map(InvoiceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @PostMapping("/appointment/{appointmentId}")
    public ResponseEntity<InvoiceResponse> createInvoiceFromAppointment(@PathVariable Long appointmentId,
                                                                       @RequestBody InvoiceFromAppointmentRequest request) {
        User currentUser = getCurrentUser();

        // Endpoint que crea una factura asociada a una cita existente
        Invoice savedInvoice = invoiceService.createInvoiceFromAppointment(appointmentId, request, currentUser);
        return ResponseEntity.ok(InvoiceResponse.fromEntity(savedInvoice));
    }

    @DeleteMapping("/{id}")
    public void deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
    }

    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> generateInvoicePdf(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Invoice invoice = invoiceService.getInvoiceById(id);

        if (!invoiceService.canAccessInvoice(invoice, currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return generatePdfResponse(invoice);
    }

    @GetMapping("/{id}/print")
    public ResponseEntity<?> printOrEmailInvoice(@PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean sendEmail) {
        User currentUser = getCurrentUser();
        Invoice invoice = invoiceService.getInvoiceById(id);

        if (!invoiceService.canAccessInvoice(invoice, currentUser)) {
            return ResponseEntity.status(403).body("No tienes permiso para acceder a esta factura");
        }

        if (sendEmail) {
            String userEmail = currentUser.getEmail();
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body("El usuario no tiene correo electronico registrado");
            }
            try {
                byte[] pdfBytes = invoicePdfService.generateInvoicePdf(invoice);
                invoiceEmailService.sendInvoiceByEmail(userEmail, pdfBytes, invoice.getId());
                return ResponseEntity.ok("Factura enviada por correo electronico a: " + userEmail);
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("No se pudo enviar el correo electronico de la factura");
            }
        } else {
            return generatePdfResponse(invoice);
        }
    }

    private ResponseEntity<byte[]> generatePdfResponse(Invoice invoice) {
        try {
            byte[] pdfBytes = invoicePdfService.generateInvoicePdf(invoice);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "factura_" + invoice.getId() + ".pdf");
            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username);

        if (currentUser == null) {
            throw new BusinessRuleException("Usuario autenticado no encontrado");
        }

        return currentUser;
    }
}
