package com.bookingdokter.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.database.DatabaseHelper;
import com.bookingdokter.app.models.User;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.PasswordUtils;

public class UserRepository {
    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public User authenticate(String email, String rawPassword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "users",
                null,
                "email = ?",
                new String[]{email.trim().toLowerCase()},
                null, null, null
        );

        User authenticatedUser = null;
        if (cursor != null && cursor.moveToFirst()) {
            String storedHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"));
            if (PasswordUtils.verifyPassword(rawPassword, storedHash)) {
                authenticatedUser = new User();
                authenticatedUser.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
                authenticatedUser.setFullName(cursor.getString(cursor.getColumnIndexOrThrow("full_name")));
                authenticatedUser.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                authenticatedUser.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                authenticatedUser.setRole(cursor.getString(cursor.getColumnIndexOrThrow("role")));
                authenticatedUser.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
            }
            cursor.close();
        }
        return authenticatedUser;
    }

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "users",
                new String[]{"user_id"},
                "email = ?",
                new String[]{email.trim().toLowerCase()},
                null, null, null
        );
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        return exists;
    }

    public long registerPatient(String fullName, String email, String phone, String rawPassword) {
        if (isEmailRegistered(email)) {
            return -2;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", fullName.trim());
        values.put("email", email.trim().toLowerCase());
        values.put("password_hash", PasswordUtils.hashPassword(rawPassword));
        values.put("phone", phone.trim());
        values.put("role", "PATIENT");
        values.put("created_at", DateTimeUtils.getCurrentTimestamp());

        return db.insert("users", null, values);
    }
}