package com.duoc.backend.dto.response;

import com.duoc.backend.model.Care;

public class CareResponse {
    private Long id;
    private String name;
    private Double cost;

    public static CareResponse fromEntity(Care care) {
        CareResponse response = new CareResponse();
        response.setId(care.getId());
        response.setName(care.getName());
        response.setCost(care.getCost());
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
