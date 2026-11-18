package com.bookingdokter.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "booking_dokter.db";
    private static final int DATABASE_VERSION = 1;
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "phone TEXT, " +
                "role TEXT NOT NULL CHECK(role IN ('PATIENT', 'ADMIN')), " +
                "created_at TEXT NOT NULL)");


        db.execSQL("CREATE TABLE specialties (" +
                "specialty_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "specialty_name TEXT UNIQUE NOT NULL, " +
                "description TEXT, " +
                "is_active INTEGER DEFAULT 1)");


        db.execSQL("CREATE TABLE doctors (" +
                "doctor_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "specialty_id INTEGER NOT NULL, " +
                "doctor_name TEXT NOT NULL, " +
                "clinic_name TEXT NOT NULL, " +
                "experience_years INTEGER NOT NULL, " +
                "consultation_fee REAL NOT NULL, " +
                "rating REAL DEFAULT 0, " +
                "review_count INTEGER DEFAULT 0, " +
                "is_active INTEGER DEFAULT 1, " +
                "FOREIGN KEY(specialty_id) REFERENCES specialties(specialty_id))");


        db.execSQL("CREATE TABLE doctor_schedules (" +
                "schedule_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "doctor_id INTEGER NOT NULL, " +
                "practice_date TEXT NOT NULL, " +
                "start_time TEXT NOT NULL, " +
                "end_time TEXT NOT NULL, " +
                "slot_duration INTEGER NOT NULL, " +
                "is_active INTEGER DEFAULT 1, " +
                "FOREIGN KEY(doctor_id) REFERENCES doctors(doctor_id))");


        db.execSQL("CREATE TABLE appointments (" +
                "appointment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "patient_id INTEGER NOT NULL, " +
                "doctor_id INTEGER NOT NULL, " +
                "schedule_id INTEGER NOT NULL, " +
                "patient_name TEXT NOT NULL, " +
                "appointment_date TEXT NOT NULL, " +
                "appointment_time TEXT NOT NULL, " +
                "visit_type TEXT NOT NULL CHECK(visit_type IN ('IN_PERSON', 'ONLINE')), " +
                "pain_level INTEGER NOT NULL CHECK(pain_level BETWEEN 1 AND 10), " +
                "status TEXT NOT NULL CHECK(status IN ('PENDING', 'CONFIRMED', 'CANCELLED')), " +
                "cancellation_reason TEXT, " +
                "created_at TEXT NOT NULL, " +
                "FOREIGN KEY(patient_id) REFERENCES users(user_id), " +
                "FOREIGN KEY(doctor_id) REFERENCES doctors(doctor_id), " +
                "FOREIGN KEY(schedule_id) REFERENCES doctor_schedules(schedule_id))");


        db.execSQL("CREATE UNIQUE INDEX idx_active_appointment_slot " +
                "ON appointments (doctor_id, appointment_date, appointment_time) " +
                "WHERE status IN ('PENDING', 'CONFIRMED')");


        db.execSQL("CREATE TABLE appointment_symptoms (" +
                "appointment_symptom_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "appointment_id INTEGER NOT NULL, " +
                "symptom_name TEXT NOT NULL, " +
                "FOREIGN KEY(appointment_id) REFERENCES appointments(appointment_id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE notifications (" +
                "notification_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "title TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "is_read INTEGER DEFAULT 0, " +
                "created_at TEXT NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES users(user_id))");


        DatabaseSeeder.seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notifications");
        db.execSQL("DROP TABLE IF EXISTS appointment_symptoms");
        db.execSQL("DROP TABLE IF EXISTS appointments");
        db.execSQL("DROP TABLE IF EXISTS doctor_schedules");
        db.execSQL("DROP TABLE IF EXISTS doctors");
        db.execSQL("DROP TABLE IF EXISTS specialties");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}