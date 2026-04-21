package com.duoc.backend.dto.request;

import com.duoc.backend.model.Patient;

public class PatientRequest {
    private Long id;
    private String name;
    private String species;
    private String breed;
    private int age;
    private String owner;

    public Patient toEntity() {
        Patient patient = new Patient();
        patient.setId(id);
        patient.setName(name);
        patient.setSpecies(species);
        patient.setBreed(breed);
        patient.setAge(age);
        patient.setOwner(owner);
        return patient;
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
