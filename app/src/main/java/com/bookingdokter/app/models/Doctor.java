package com.bookingdokter.app.models;

public class Doctor {
    private int doctorId;
    private int specialtyId;
    private String specialtyName;
    private String doctorName;
    private String clinicName;
    private int experienceYears;
    private double consultationFee;
    private double rating;
    private int reviewCount;
    private int isActive;

    public Doctor() {}

    public Doctor(int doctorId, int specialtyId, String doctorName, String clinicName,
                  int experienceYears, double consultationFee, double rating, int reviewCount, int isActive) {
        this.doctorId = doctorId;
        this.specialtyId = specialtyId;
        this.doctorName = doctorName;
        this.clinicName = clinicName;
        this.experienceYears = experienceYears;
        this.consultationFee = consultationFee;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.isActive = isActive;
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public int getSpecialtyId() { return specialtyId; }
    public void setSpecialtyId(int specialtyId) { this.specialtyId = specialtyId; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getClinicName() { return clinicName; }
    public void setClinicName(String clinicName) { this.clinicName = clinicName; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }
}