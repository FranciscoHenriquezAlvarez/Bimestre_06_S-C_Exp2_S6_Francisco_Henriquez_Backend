package com.duoc.backend.dto.request;

import com.duoc.backend.model.Care;

public class CareRequest {
    private Long id;
    private String name;
    private Double cost;

    public Care toEntity() {
        Care care = new Care();
        care.setId(id);
        care.setName(name);
        care.setCost(cost);
        return care;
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
