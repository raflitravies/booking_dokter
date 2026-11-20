package com.bookingdokter.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.database.DatabaseHelper;
import com.bookingdokter.app.models.DoctorSchedule;
import com.bookingdokter.app.utils.DateTimeUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScheduleRepository {
    private final DatabaseHelper dbHelper;

    public ScheduleRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<DoctorSchedule> getSchedulesByDoctor(int doctorId, boolean activeFutureOnly) {
        List<DoctorSchedule> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection;
        String[] args;
        if (activeFutureOnly) {
            selection = "doctor_id = ? AND is_active = 1 AND practice_date >= ?";
            args = new String[]{String.valueOf(doctorId), DateTimeUtils.getTodayDate()};
        } else {
            selection = "doctor_id = ?";
            args = new String[]{String.valueOf(doctorId)};
        }

        Cursor cursor = db.query("doctor_schedules", null, selection, args, null, null,
                "practice_date ASC, start_time ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToSchedule(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<DoctorSchedule> getSchedulesByDoctorAndDate(int doctorId, String practiceDate) {
        List<DoctorSchedule> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "doctor_schedules",
                null,
                "doctor_id = ? AND practice_date = ? AND is_active = 1",
                new String[]{String.valueOf(doctorId), practiceDate},
                null, null,
                "start_time ASC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToSchedule(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<String> getAvailableDatesForDoctor(int doctorId) {
        List<String> dates = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT DISTINCT practice_date FROM doctor_schedules " +
                        "WHERE doctor_id = ? AND is_active = 1 AND practice_date >= ? " +
                        "ORDER BY practice_date ASC",
                new String[]{String.valueOf(doctorId), DateTimeUtils.getTodayDate()}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                dates.add(cursor.getString(0));
            }
            cursor.close();
        }
        return dates;
    }

    public List<String> getAvailableSlots(DoctorSchedule schedule) {
        List<String> allSlots = DateTimeUtils.generateSlots(
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getSlotDuration()
        );
        Set<String> occupiedSlots = getOccupiedSlots(schedule.getDoctorId(), schedule.getPracticeDate());
        List<String> available = new ArrayList<>();
        for (String slot : allSlots) {
            if (!occupiedSlots.contains(slot)) {
                available.add(slot);
            }
        }
        return available;
    }

    public Set<String> getOccupiedSlots(int doctorId, String practiceDate) {
        Set<String> occupied = new HashSet<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT appointment_time FROM appointments " +
                        "WHERE doctor_id = ? AND appointment_date = ? AND status IN ('PENDING', 'CONFIRMED')",
                new String[]{String.valueOf(doctorId), practiceDate}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                occupied.add(cursor.getString(0));
            }
            cursor.close();
        }
        return occupied;
    }

    public String saveSchedule(DoctorSchedule schedule) {
        if (schedule.getDoctorId() <= 0) {
            return "Invalid doctor selection.";
        }
        if (DateTimeUtils.isPastDate(schedule.getPracticeDate())) {
            return "Practice date cannot be in the past.";
        }
        int startMin = DateTimeUtils.timeToMinutes(schedule.getStartTime());
        int endMin = DateTimeUtils.timeToMinutes(schedule.getEndTime());
        if (endMin <= startMin) {
            return "End time must be later than start time.";
        }
        if (schedule.getSlotDuration() <= 0) {
            return "Slot duration must be greater than zero.";
        }
        if (hasOverlappingSchedule(schedule)) {
            return "Schedule overlaps with an existing practice session on this date.";
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("doctor_id", schedule.getDoctorId());
        values.put("practice_date", schedule.getPracticeDate());
        values.put("start_time", schedule.getStartTime());
        values.put("end_time", schedule.getEndTime());
        values.put("slot_duration", schedule.getSlotDuration());
        values.put("is_active", schedule.getIsActive());

        if (schedule.getScheduleId() > 0) {
            if (hasActiveAppointmentsOnSchedule(schedule.getScheduleId())) {
                return "Cannot modify a schedule that already has active bookings.";
            }
            db.update("doctor_schedules", values, "schedule_id = ?",
                    new String[]{String.valueOf(schedule.getScheduleId())});
        } else {
            db.insert("doctor_schedules", null, values);
        }
        return "SUCCESS";
    }

    public String toggleScheduleStatus(int scheduleId, int newStatus) {
        if (newStatus == 0 && hasActiveAppointmentsOnSchedule(scheduleId)) {
            return "Cannot deactivate a schedule with active PENDING or CONFIRMED appointments.";
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_active", newStatus);
        db.update("doctor_schedules", values, "schedule_id = ?", new String[]{String.valueOf(scheduleId)});
        return "SUCCESS";
    }

    private boolean hasOverlappingSchedule(DoctorSchedule target) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "doctor_schedules",
                null,
                "doctor_id = ? AND practice_date = ? AND is_active = 1 AND schedule_id != ?",
                new String[]{
                        String.valueOf(target.getDoctorId()),
                        target.getPracticeDate(),
                        String.valueOf(target.getScheduleId())
                },
                null, null, null
        );

        int newStart = DateTimeUtils.timeToMinutes(target.getStartTime());
        int newEnd = DateTimeUtils.timeToMinutes(target.getEndTime());
        boolean overlap = false;

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int existingStart = DateTimeUtils.timeToMinutes(cursor.getString(cursor.getColumnIndexOrThrow("start_time")));
                int existingEnd = DateTimeUtils.timeToMinutes(cursor.getString(cursor.getColumnIndexOrThrow("end_time")));
                if (newStart < existingEnd && newEnd > existingStart) {
                    overlap = true;
                    break;
                }
            }
            cursor.close();
        }
        return overlap;
    }

    public boolean hasActiveAppointmentsOnSchedule(int scheduleId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE schedule_id = ? AND status IN ('PENDING', 'CONFIRMED')",
                new String[]{String.valueOf(scheduleId)}
        );
        boolean hasActive = false;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                hasActive = cursor.getInt(0) > 0;
            }
            cursor.close();
        }
        return hasActive;
    }

    private DoctorSchedule mapCursorToSchedule(Cursor cursor) {
        DoctorSchedule s = new DoctorSchedule();
        s.setScheduleId(cursor.getInt(cursor.getColumnIndexOrThrow("schedule_id")));
        s.setDoctorId(cursor.getInt(cursor.getColumnIndexOrThrow("doctor_id")));
        s.setPracticeDate(cursor.getString(cursor.getColumnIndexOrThrow("practice_date")));
        s.setStartTime(cursor.getString(cursor.getColumnIndexOrThrow("start_time")));
        s.setEndTime(cursor.getString(cursor.getColumnIndexOrThrow("end_time")));
        s.setSlotDuration(cursor.getInt(cursor.getColumnIndexOrThrow("slot_duration")));
        s.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")));
        return s;
    }
    public List<DoctorSchedule> getSchedulesByDate(String practiceDate) {
        List<DoctorSchedule> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "doctor_schedules",
                null,
                "practice_date = ? AND is_active = 1",
                new String[]{practiceDate},
                null, null,
                "doctor_id ASC, start_time ASC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToSchedule(cursor));
            }
            cursor.close();
        }
        return list;
    }
}