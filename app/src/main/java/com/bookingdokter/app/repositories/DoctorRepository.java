package com.bookingdokter.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.database.DatabaseHelper;
import com.bookingdokter.app.models.Doctor;
import java.util.ArrayList;
import java.util.List;

public class DoctorRepository {
    private final DatabaseHelper dbHelper;

    public DoctorRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Doctor> getDoctors(boolean activeOnly, Integer specialtyId, String keyword) {
        List<Doctor> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT d.*, s.specialty_name, s.description AS specialty_desc " +
                        "FROM doctors d " +
                        "INNER JOIN specialties s ON d.specialty_id = s.specialty_id WHERE 1=1 "
        );
        List<String> args = new ArrayList<>();

        if (activeOnly) {
            query.append("AND d.is_active = 1 AND s.is_active = 1 ");
        }
        if (specialtyId != null && specialtyId > 0) {
            query.append("AND d.specialty_id = ? ");
            args.add(String.valueOf(specialtyId));
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.append("AND (d.doctor_name LIKE ? OR d.clinic_name LIKE ? OR s.specialty_name LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            args.add(pattern);
            args.add(pattern);
            args.add(pattern);
        }
        query.append("ORDER BY d.doctor_id ASC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToDoctor(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public Doctor getDoctorById(int doctorId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT d.*, s.specialty_name, s.description AS specialty_desc " +
                "FROM doctors d INNER JOIN specialties s ON d.specialty_id = s.specialty_id " +
                "WHERE d.doctor_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(doctorId)});
        Doctor doctor = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                doctor = mapCursorToDoctor(cursor);
            }
            cursor.close();
        }
        return doctor;
    }

    public int getActiveDoctorCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM doctors WHERE is_active = 1", null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public long insertDoctor(Doctor doctor) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("specialty_id", doctor.getSpecialtyId());
        values.put("doctor_name", doctor.getDoctorName().trim());
        values.put("clinic_name", doctor.getClinicName().trim());
        values.put("experience_years", doctor.getExperienceYears());
        values.put("consultation_fee", doctor.getConsultationFee());
        values.put("rating", doctor.getRating() > 0 ? doctor.getRating() : 4.8);
        values.put("review_count", doctor.getReviewCount() > 0 ? doctor.getReviewCount() : 10);
        values.put("is_active", 1);
        return db.insert("doctors", null, values);
    }

    public int updateDoctor(Doctor doctor) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("specialty_id", doctor.getSpecialtyId());
        values.put("doctor_name", doctor.getDoctorName().trim());
        values.put("clinic_name", doctor.getClinicName().trim());
        values.put("experience_years", doctor.getExperienceYears());
        values.put("consultation_fee", doctor.getConsultationFee());
        values.put("is_active", doctor.getIsActive());
        return db.update("doctors", values, "doctor_id = ?", new String[]{String.valueOf(doctor.getDoctorId())});
    }

    private Doctor mapCursorToDoctor(Cursor cursor) {
        Doctor d = new Doctor();
        d.setDoctorId(cursor.getInt(cursor.getColumnIndexOrThrow("doctor_id")));
        d.setSpecialtyId(cursor.getInt(cursor.getColumnIndexOrThrow("specialty_id")));
        d.setSpecialtyName(cursor.getString(cursor.getColumnIndexOrThrow("specialty_name")));
        d.setDoctorName(cursor.getString(cursor.getColumnIndexOrThrow("doctor_name")));
        d.setClinicName(cursor.getString(cursor.getColumnIndexOrThrow("clinic_name")));
        d.setExperienceYears(cursor.getInt(cursor.getColumnIndexOrThrow("experience_years")));
        d.setConsultationFee(cursor.getDouble(cursor.getColumnIndexOrThrow("consultation_fee")));
        d.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow("rating")));
        d.setReviewCount(cursor.getInt(cursor.getColumnIndexOrThrow("review_count")));
        d.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")));
        return d;
    }
}