package com.bookingdokter.app.models;

public class Specialty {
    private int specialtyId;
    private String specialtyName;
    private String description;
    private int isActive;

    public Specialty() {}

    public Specialty(int specialtyId, String specialtyName, String description, int isActive) {
        this.specialtyId = specialtyId;
        this.specialtyName = specialtyName;
        this.description = description;
        this.isActive = isActive;
    }

    public int getSpecialtyId() { return specialtyId; }
    public void setSpecialtyId(int specialtyId) { this.specialtyId = specialtyId; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    @Override
    public String toString() {
        return description != null && !description.isEmpty() ? description : specialtyName;
    }
}