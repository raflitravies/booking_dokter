package com.bookingdokter.app.models;

public class DoctorSchedule {
    private int scheduleId;
    private int doctorId;
    private String practiceDate;
    private String startTime;
    private String endTime;
    private int slotDuration;
    private int isActive;

    public DoctorSchedule() {}

    public DoctorSchedule(int scheduleId, int doctorId, String practiceDate, String startTime,
                          String endTime, int slotDuration, int isActive) {
        this.scheduleId = scheduleId;
        this.doctorId = doctorId;
        this.practiceDate = practiceDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotDuration = slotDuration;
        this.isActive = isActive;
    }

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getPracticeDate() { return practiceDate; }
    public void setPracticeDate(String practiceDate) { this.practiceDate = practiceDate; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public int getSlotDuration() { return slotDuration; }
    public void setSlotDuration(int slotDuration) { this.slotDuration = slotDuration; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }
}