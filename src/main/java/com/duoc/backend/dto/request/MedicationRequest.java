package com.duoc.backend.dto.request;

import com.duoc.backend.model.Medication;

public class MedicationRequest {
    private Long id;
    private String name;
    private Double cost;

    public Medication toEntity() {
        Medication medication = new Medication();
        medication.setId(id);
        medication.setName(name);
        medication.setCost(cost);
        return medication;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }
}
