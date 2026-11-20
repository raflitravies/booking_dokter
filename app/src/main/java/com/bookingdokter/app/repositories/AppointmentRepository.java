package com.bookingdokter.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.database.DatabaseHelper;
import com.bookingdokter.app.models.Appointment;
import com.bookingdokter.app.utils.DateTimeUtils;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository {
    private final DatabaseHelper dbHelper;

    public AppointmentRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public String createAppointment(Appointment appointment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            if (DateTimeUtils.isPastDate(appointment.getAppointmentDate())) {
                return "Cannot book an appointment on a past date.";
            }

            Cursor userCursor = db.rawQuery(
                    "SELECT user_id FROM users WHERE user_id = ? AND role = 'PATIENT'",
                    new String[]{String.valueOf(appointment.getPatientId())}
            );
            boolean validPatient = userCursor != null && userCursor.moveToFirst();
            if (userCursor != null) userCursor.close();
            if (!validPatient) {
                return "Invalid patient account.";
            }

            Cursor docCursor = db.rawQuery(
                    "SELECT doctor_id FROM doctors WHERE doctor_id = ? AND is_active = 1",
                    new String[]{String.valueOf(appointment.getDoctorId())}
            );
            boolean activeDoctor = docCursor != null && docCursor.moveToFirst();
            if (docCursor != null) docCursor.close();
            if (!activeDoctor) {
                return "Selected doctor is no longer active.";
            }

            Cursor schCursor = db.rawQuery(
                    "SELECT start_time, end_time, slot_duration FROM doctor_schedules " +
                            "WHERE schedule_id = ? AND doctor_id = ? AND practice_date = ? AND is_active = 1",
                    new String[]{
                            String.valueOf(appointment.getScheduleId()),
                            String.valueOf(appointment.getDoctorId()),
                            appointment.getAppointmentDate()
                    }
            );
            boolean validSlot = false;
            if (schCursor != null) {
                if (schCursor.moveToFirst()) {
                    String start = schCursor.getString(0);
                    String end = schCursor.getString(1);
                    int dur = schCursor.getInt(2);
                    List<String> generatedSlots = DateTimeUtils.generateSlots(start, end, dur);
                    validSlot = generatedSlots.contains(appointment.getAppointmentTime());
                }
                schCursor.close();
            }
            if (!validSlot) {
                return "Selected schedule slot is no longer available.";
            }

            Cursor existCursor = db.rawQuery(
                    "SELECT appointment_id FROM appointments " +
                            "WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ? " +
                            "AND status IN ('PENDING', 'CONFIRMED')",
                    new String[]{
                            String.valueOf(appointment.getDoctorId()),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime()
                    }
            );
            boolean slotTaken = existCursor != null && existCursor.moveToFirst();
            if (existCursor != null) existCursor.close();
            if (slotTaken) {
                return "This time slot is no longer available. Please choose another time.";
            }

            ContentValues values = new ContentValues();
            values.put("patient_id", appointment.getPatientId());
            values.put("doctor_id", appointment.getDoctorId());
            values.put("schedule_id", appointment.getScheduleId());
            values.put("patient_name", appointment.getPatientName().trim());
            values.put("appointment_date", appointment.getAppointmentDate());
            values.put("appointment_time", appointment.getAppointmentTime());
            values.put("visit_type", appointment.getVisitType());
            values.put("pain_level", appointment.getPainLevel());
            values.put("status", "PENDING");
            values.put("created_at", DateTimeUtils.getCurrentTimestamp());

            long appointmentId = db.insertOrThrow("appointments", null, values);

            if (appointment.getSymptoms() != null) {
                for (String symptom : appointment.getSymptoms()) {
                    if (symptom != null && !symptom.trim().isEmpty()) {
                        ContentValues symValues = new ContentValues();
                        symValues.put("appointment_id", appointmentId);
                        symValues.put("symptom_name", symptom.trim());
                        db.insertOrThrow("appointment_symptoms", null, symValues);
                    }
                }
            }

            db.setTransactionSuccessful();
            return "SUCCESS";
        } catch (SQLiteConstraintException e) {
            return "This time slot is no longer available. Please choose another time.";
        } catch (Exception e) {
            return "Failed to submit booking: " + e.getMessage();
        } finally {
            db.endTransaction();
        }
    }

    public boolean confirmAppointment(int appointmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor cursor = db.rawQuery(
                    "SELECT a.patient_id, a.appointment_date, a.appointment_time, d.doctor_name " +
                            "FROM appointments a INNER JOIN doctors d ON a.doctor_id = d.doctor_id " +
                            "WHERE a.appointment_id = ? AND a.status = 'PENDING'",
                    new String[]{String.valueOf(appointmentId)}
            );
            if (cursor == null || !cursor.moveToFirst()) {
                if (cursor != null) cursor.close();
                return false;
            }
            int patientId = cursor.getInt(0);
            String date = cursor.getString(1);
            String time = cursor.getString(2);
            String doctorName = cursor.getString(3);
            cursor.close();

            ContentValues values = new ContentValues();
            values.put("status", "CONFIRMED");
            int updated = db.update("appointments", values, "appointment_id = ?",
                    new String[]{String.valueOf(appointmentId)});

            if (updated > 0) {
                insertNotification(db, patientId,
                        "Booking Confirmed",
                        "Your appointment with " + doctorName + " on " + date + " at " + time + " has been confirmed.");
                db.setTransactionSuccessful();
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean rejectAppointment(int appointmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor cursor = db.rawQuery(
                    "SELECT a.patient_id, a.appointment_date, a.appointment_time, d.doctor_name " +
                            "FROM appointments a INNER JOIN doctors d ON a.doctor_id = d.doctor_id " +
                            "WHERE a.appointment_id = ? AND a.status = 'PENDING'",
                    new String[]{String.valueOf(appointmentId)}
            );
            if (cursor == null || !cursor.moveToFirst()) {
                if (cursor != null) cursor.close();
                return false;
            }
            int patientId = cursor.getInt(0);
            String date = cursor.getString(1);
            String time = cursor.getString(2);
            String doctorName = cursor.getString(3);
            cursor.close();

            ContentValues values = new ContentValues();
            values.put("status", "CANCELLED");
            values.put("cancellation_reason", "ADMIN_REJECTED");
            int updated = db.update("appointments", values, "appointment_id = ?",
                    new String[]{String.valueOf(appointmentId)});

            if (updated > 0) {
                insertNotification(db, patientId,
                        "Booking Rejected",
                        "Your appointment request with " + doctorName + " on " + date + " at " + time + " was declined by Admin.");
                db.setTransactionSuccessful();
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean cancelAppointmentByPatient(int appointmentId, int patientId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("status", "CANCELLED");
            values.put("cancellation_reason", "PATIENT_CANCELLED");
            int updated = db.update("appointments", values,
                    "appointment_id = ? AND patient_id = ? AND status = 'PENDING'",
                    new String[]{String.valueOf(appointmentId), String.valueOf(patientId)});
            if (updated > 0) {
                db.setTransactionSuccessful();
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public List<Appointment> getAppointmentsByPatient(int patientId, String statusFilter) {
        List<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT a.*, d.doctor_name, d.clinic_name, d.consultation_fee, s.specialty_name " +
                        "FROM appointments a " +
                        "INNER JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "INNER JOIN specialties s ON d.specialty_id = s.specialty_id " +
                        "WHERE a.patient_id = ? "
        );
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(patientId));

        if (statusFilter != null && !statusFilter.equals("ALL")) {
            sql.append("AND a.status = ? ");
            args.add(statusFilter);
        }
        sql.append("ORDER BY a.appointment_id DESC");

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Appointment appt = mapCursorToAppointment(cursor);
                appt.setSymptoms(getSymptomsForAppointment(db, appt.getAppointmentId()));
                list.add(appt);
            }
            cursor.close();
        }
        return list;
    }

    public List<Appointment> getAllAppointmentsForAdmin(String statusFilter) {
        List<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT a.*, d.doctor_name, d.clinic_name, d.consultation_fee, s.specialty_name " +
                        "FROM appointments a " +
                        "INNER JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "INNER JOIN specialties s ON d.specialty_id = s.specialty_id " +
                        "WHERE 1=1 "
        );
        List<String> args = new ArrayList<>();

        if (statusFilter != null && !statusFilter.equals("ALL")) {
            sql.append("AND a.status = ? ");
            args.add(statusFilter);
        }
        sql.append("ORDER BY CASE WHEN a.status = 'PENDING' THEN 0 ELSE 1 END, a.appointment_id DESC");

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Appointment appt = mapCursorToAppointment(cursor);
                appt.setSymptoms(getSymptomsForAppointment(db, appt.getAppointmentId()));
                list.add(appt);
            }
            cursor.close();
        }
        return list;
    }

    public int getTodayBookingCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE appointment_date = ? AND status != 'CANCELLED'",
                new String[]{DateTimeUtils.getTodayDate()}
        );
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getPendingBookingCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM appointments WHERE status = 'PENDING'", null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public List<String> getUnreadNotifications(int userId) {
        List<String> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT notification_id, title, message FROM notifications WHERE user_id = ? AND is_read = 0 ORDER BY notification_id ASC",
                new String[]{String.valueOf(userId)}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String msg = cursor.getString(2);
                messages.add(title + ": " + msg);

                ContentValues values = new ContentValues();
                values.put("is_read", 1);
                db.update("notifications", values, "notification_id = ?", new String[]{String.valueOf(id)});
            }
            cursor.close();
        }
        return messages;
    }

    private void insertNotification(SQLiteDatabase db, int userId, String title, String message) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("message", message);
        values.put("is_read", 0);
        values.put("created_at", DateTimeUtils.getCurrentTimestamp());
        db.insert("notifications", null, values);
    }

    private List<String> getSymptomsForAppointment(SQLiteDatabase db, int appointmentId) {
        List<String> symptoms = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT symptom_name FROM appointment_symptoms WHERE appointment_id = ?",
                new String[]{String.valueOf(appointmentId)}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                symptoms.add(cursor.getString(0));
            }
            cursor.close();
        }
        return symptoms;
    }

    private Appointment mapCursorToAppointment(Cursor cursor) {
        Appointment a = new Appointment();
        a.setAppointmentId(cursor.getInt(cursor.getColumnIndexOrThrow("appointment_id")));
        a.setPatientId(cursor.getInt(cursor.getColumnIndexOrThrow("patient_id")));
        a.setDoctorId(cursor.getInt(cursor.getColumnIndexOrThrow("doctor_id")));
        a.setScheduleId(cursor.getInt(cursor.getColumnIndexOrThrow("schedule_id")));
        a.setPatientName(cursor.getString(cursor.getColumnIndexOrThrow("patient_name")));
        a.setAppointmentDate(cursor.getString(cursor.getColumnIndexOrThrow("appointment_date")));
        a.setAppointmentTime(cursor.getString(cursor.getColumnIndexOrThrow("appointment_time")));
        a.setVisitType(cursor.getString(cursor.getColumnIndexOrThrow("visit_type")));
        a.setPainLevel(cursor.getInt(cursor.getColumnIndexOrThrow("pain_level")));
        a.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        a.setCancellationReason(cursor.getString(cursor.getColumnIndexOrThrow("cancellation_reason")));
        a.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        a.setDoctorName(cursor.getString(cursor.getColumnIndexOrThrow("doctor_name")));
        a.setClinicName(cursor.getString(cursor.getColumnIndexOrThrow("clinic_name")));
        a.setConsultationFee(cursor.getDouble(cursor.getColumnIndexOrThrow("consultation_fee")));
        a.setSpecialtyName(cursor.getString(cursor.getColumnIndexOrThrow("specialty_name")));
        return a;
    }
}