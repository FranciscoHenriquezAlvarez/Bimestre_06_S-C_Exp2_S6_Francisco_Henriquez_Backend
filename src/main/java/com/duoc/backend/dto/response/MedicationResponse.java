package com.duoc.backend.dto.response;

import com.duoc.backend.model.Medication;

public class MedicationResponse {
    private Long id;
    private String name;
    private Double cost;

    public static MedicationResponse fromEntity(Medication medication) {
        MedicationResponse response = new MedicationResponse();
        response.setId(medication.getId());
        response.setName(medication.getName());
        response.setCost(medication.getCost());
        return response;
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
