package com.duoc.backend.dto.response;

import com.duoc.backend.model.Care;
import com.duoc.backend.model.Invoice;
import com.duoc.backend.model.Medication;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class InvoiceResponse {
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private String patientName;
    private String owner;
    private String veterinarian;
    private LocalDate date;
    private LocalTime time;
    private Double totalCost;
    private String createdBy;
    private List<Long> careIds = new ArrayList<>();
    private List<String> careNames = new ArrayList<>();
    private List<Long> medicationIds = new ArrayList<>();
    private List<String> medicationNames = new ArrayList<>();

    public static InvoiceResponse fromEntity(Invoice invoice) {
        InvoiceResponse response = new InvoiceResponse();
        response.setId(invoice.getId());
        response.setPatientName(invoice.getPatientName());
        response.setOwner(invoice.getOwner());
        response.setDate(invoice.getDate());
        response.setTime(invoice.getTime());
        response.setTotalCost(invoice.getTotalCost());

        if (invoice.getAppointment() != null) {
            response.setAppointmentId(invoice.getAppointment().getId());
            response.setVeterinarian(invoice.getAppointment().getVeterinarian());

            if (invoice.getAppointment().getPatient() != null) {
                response.setPatientId(invoice.getAppointment().getPatient().getId());
            }
        }

        if (invoice.getUser() != null) {
            response.setCreatedBy(invoice.getUser().getUsername());
        }

        for (Care care : invoice.getCares()) {
            response.getCareIds().add(care.getId());
            response.getCareNames().add(care.getName());
        }

        for (Medication medication : invoice.getMedications()) {
            response.getMedicationIds().add(medication.getId());
            response.getMedicationNames().add(medication.getName());
        }

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getVeterinarian() {
        return veterinarian;
    }

    public void setVeterinarian(String veterinarian) {
        this.veterinarian = veterinarian;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<Long> getCareIds() {
        return careIds;
    }

    public void setCareIds(List<Long> careIds) {
        this.careIds = careIds;
    }

    public List<String> getCareNames() {
        return careNames;
    }

    public void setCareNames(List<String> careNames) {
        this.careNames = careNames;
    }

    public List<Long> getMedicationIds() {
        return medicationIds;
    }

    public void setMedicationIds(List<Long> medicationIds) {
        this.medicationIds = medicationIds;
    }

    public List<String> getMedicationNames() {
        return medicationNames;
    }

    public void setMedicationNames(List<String> medicationNames) {
        this.medicationNames = medicationNames;
    }
}
