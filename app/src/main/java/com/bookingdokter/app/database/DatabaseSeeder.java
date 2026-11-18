package com.bookingdokter.app.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.utils.PasswordUtils;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DatabaseSeeder {

    public static void seedInitialData(SQLiteDatabase db) {
        String now = getCurrentTimestamp();


        insertUser(db, "Administrator Klinik", "admin@bookingdokter.com", "admin123", "081200000001", "ADMIN", now);
        insertUser(db, "Budi Hartono", "budi@gmail.com", "patient123", "081234567890", "PATIENT", now);


        long spGigi    = insertSpecialty(db, "GIGI", "Dokter Gigi");
        long spJantung = insertSpecialty(db, "JANTUNG", "Dokter Jantung");
        long spMata    = insertSpecialty(db, "MATA", "Dokter Mata");
        long spAnak    = insertSpecialty(db, "ANAK", "Dokter Anak");
        long spSaraf   = insertSpecialty(db, "SARAF", "Dokter Saraf");
        long spUmum    = insertSpecialty(db, "UMUM", "Dokter Umum");

        long[] doctorIds = new long[12];
        doctorIds[0]  = insertDoctor(db, spJantung, "dr. Andi Pratama, Sp.JP", "RS Mitra Sehat - Lantai 2", 8, 250000, 4.9, 128);
        doctorIds[1]  = insertDoctor(db, spJantung, "dr. Maya Putri, Sp.JP", "RS Mitra Sehat - Lantai 2", 6, 220000, 4.8, 94);
        doctorIds[2]  = insertDoctor(db, spGigi, "drg. Budi Santoso", "Klinik Gigi Sehat - Ruang 1", 10, 150000, 4.9, 210);
        doctorIds[3]  = insertDoctor(db, spGigi, "drg. Citra Lestari", "Klinik Gigi Sehat - Ruang 2", 5, 130000, 4.7, 76);
        doctorIds[4]  = insertDoctor(db, spMata, "dr. Rina Amelia, Sp.M", "RS Mitra Sehat - Poli Mata", 7, 200000, 4.8, 112);
        doctorIds[5]  = insertDoctor(db, spMata, "dr. Dimas Saputra, Sp.M", "RS Mitra Sehat - Poli Mata", 4, 180000, 4.6, 53);
        doctorIds[6]  = insertDoctor(db, spAnak, "dr. Siti Rahma, Sp.A", "RS Mitra Sehat - Sayap Anak", 9, 185000, 4.9, 185);
        doctorIds[7]  = insertDoctor(db, spAnak, "dr. Fajar Nugraha, Sp.A", "RS Mitra Sehat - Sayap Anak", 6, 170000, 4.7, 89);
        doctorIds[8]  = insertDoctor(db, spSaraf, "dr. Rizky Maulana, Sp.S", "RS Mitra Sehat - Lantai 3", 8, 240000, 4.8, 102);
        doctorIds[9]  = insertDoctor(db, spSaraf, "dr. Nabila Zahra, Sp.S", "RS Mitra Sehat - Lantai 3", 5, 210000, 4.7, 64);
        doctorIds[10] = insertDoctor(db, spUmum, "dr. Aditya Wijaya", "Klinik Utama - Ruang A", 7, 100000, 4.8, 310);
        doctorIds[11] = insertDoctor(db, spUmum, "dr. Intan Permata", "Klinik Utama - Ruang B", 3, 90000, 4.6, 48);


        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, dayOffset);
            String practiceDate = dateFormat.format(cal.getTime());

            for (int i = 0; i < doctorIds.length; i++) {
                insertSchedule(db, doctorIds[i], practiceDate, "09:00", "11:30", 30);


                if (i % 2 == 0) {
                    insertSchedule(db, doctorIds[i], practiceDate, "14:00", "16:00", 30);
                }
            }
        }
    }

    private static void insertUser(SQLiteDatabase db, String name, String email, String rawPassword,
                                   String phone, String role, String createdAt) {
        ContentValues values = new ContentValues();
        values.put("full_name", name);
        values.put("email", email);
        values.put("password_hash", PasswordUtils.hashPassword(rawPassword));
        values.put("phone", phone);
        values.put("role", role);
        values.put("created_at", createdAt);
        db.insert("users", null, values);
    }

    private static long insertSpecialty(SQLiteDatabase db, String name, String description) {
        ContentValues values = new ContentValues();
        values.put("specialty_name", name);
        values.put("description", description);
        values.put("is_active", 1);
        return db.insert("specialties", null, values);
    }

    private static long insertDoctor(SQLiteDatabase db, long specialtyId, String name, String clinic,
                                     int expYears, double fee, double rating, int reviewCount) {
        ContentValues values = new ContentValues();
        values.put("specialty_id", specialtyId);
        values.put("doctor_name", name);
        values.put("clinic_name", clinic);
        values.put("experience_years", expYears);
        values.put("consultation_fee", fee);
        values.put("rating", rating);
        values.put("review_count", reviewCount);
        values.put("is_active", 1);
        return db.insert("doctors", null, values);
    }

    private static void insertSchedule(SQLiteDatabase db, long doctorId, String date,
                                       String start, String end, int duration) {
        ContentValues values = new ContentValues();
        values.put("doctor_id", doctorId);
        values.put("practice_date", date);
        values.put("start_time", start);
        values.put("end_time", end);
        values.put("slot_duration", duration);
        values.put("is_active", 1);
        db.insert("doctor_schedules", null, values);
    }

    private static String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
    }
}