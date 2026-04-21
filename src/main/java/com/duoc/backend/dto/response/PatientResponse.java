package com.duoc.backend.dto.response;

import com.duoc.backend.model.Patient;

public class PatientResponse {
    private Long id;
    private String name;
    private String species;
    private String breed;
    private int age;
    private String owner;

    public static PatientResponse fromEntity(Patient patient) {
        PatientResponse response = new PatientResponse();
        response.setId(patient.getId());
        response.setName(patient.getName());
        response.setSpecies(patient.getSpecies());
        response.setBreed(patient.getBreed());
        response.setAge(patient.getAge());
        response.setOwner(patient.getOwner());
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

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }
}
