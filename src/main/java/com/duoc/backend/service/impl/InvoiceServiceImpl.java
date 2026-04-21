package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.InvoiceFromAppointmentRequest;
import com.duoc.backend.exception.BusinessRuleException;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Appointment;
import com.duoc.backend.model.Care;
import com.duoc.backend.model.Invoice;
import com.duoc.backend.model.Medication;
import com.duoc.backend.model.Patient;
import com.duoc.backend.model.User;
import com.duoc.backend.repository.AppointmentRepository;
import com.duoc.backend.repository.CareRepository;
import com.duoc.backend.repository.InvoiceRepository;
import com.duoc.backend.repository.MedicationRepository;
import com.duoc.backend.service.InvoiceService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicationRepository medicationRepository;
    private final CareRepository careRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository,
                              AppointmentRepository appointmentRepository,
                              MedicationRepository medicationRepository,
                              CareRepository careRepository) {
        this.invoiceRepository = invoiceRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicationRepository = medicationRepository;
        this.careRepository = careRepository;
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    @Override
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con id " + id));
    }

    @Override
    public List<Invoice> getInvoicesByAppointmentId(Long appointmentId) {
        if (!appointmentRepository.existsById(appointmentId)) {
            throw new ResourceNotFoundException("Cita no encontrada con id " + appointmentId);
        }
        return invoiceRepository.findByAppointmentIdOrderByIdDesc(appointmentId);
    }

    @Override
    public Invoice createInvoiceFromAppointment(Long appointmentId, InvoiceFromAppointmentRequest request, User currentUser) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con id " + appointmentId));

        Patient patient = appointment.getPatient();
        if (patient == null) {
            throw new BusinessRuleException("La cita debe tener un paciente asociado para generar la factura");
        }

        Set<Care> validCares = loadCares(request.getCareIds());
        Set<Medication> validMedications = loadMedications(request.getMedicationIds());

        double totalCareCost = validCares.stream().mapToDouble(Care::getCost).sum();
        double totalMedicationCost = validMedications.stream().mapToDouble(Medication::getCost).sum();

        Invoice invoice = new Invoice();

        // La factura usa la informacion de la cita y del paciente
        invoice.setAppointment(appointment);
        invoice.setPatientName(patient.getName());
        invoice.setOwner(patient.getOwner());
        invoice.setDate(appointment.getDate());
        invoice.setTime(appointment.getTime());
        invoice.setCares(validCares);
        invoice.setMedications(validMedications);
        invoice.setUser(currentUser);
        invoice.setTotalCost(totalCareCost + totalMedicationCost);

        return invoiceRepository.save(invoice);
    }

    private Set<Care> loadCares(List<Long> requestedIds) {
        List<Long> safeIds = requestedIds == null ? Collections.emptyList() : requestedIds;
        Set<Long> uniqueIds = new LinkedHashSet<>(safeIds);
        List<Care> cares = uniqueIds.isEmpty() ? Collections.emptyList() : careRepository.findAllById(uniqueIds);

        if (cares.size() != uniqueIds.size()) {
            throw new BusinessRuleException("Algunos servicios no existen en la base de datos");
        }

        return new LinkedHashSet<>(cares);
    }

    private Set<Medication> loadMedications(List<Long> requestedIds) {
        List<Long> safeIds = requestedIds == null ? Collections.emptyList() : requestedIds;
        Set<Long> uniqueIds = new LinkedHashSet<>(safeIds);
        List<Medication> medications = uniqueIds.isEmpty() ? Collections.emptyList() : medicationRepository.findAllById(uniqueIds);

        if (medications.size() != uniqueIds.size()) {
            throw new BusinessRuleException("Algunos medicamentos no existen en la base de datos");
        }

        return new LinkedHashSet<>(medications);
    }

    @Override
    public boolean canAccessInvoice(Invoice invoice, User currentUser) {
        // La regla de propietario queda en el servicio para no duplicar autorizacion dentro del controlador.
        return invoice != null
                && invoice.getUser() != null
                && currentUser != null
                && invoice.getUser().getUsername().equals(currentUser.getUsername());
    }

    @Override
    public void deleteInvoice(Long id) {
        if (!invoiceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Factura no encontrada con id " + id);
        }
        invoiceRepository.deleteById(id);
    }
}
