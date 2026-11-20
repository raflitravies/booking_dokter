package com.bookingdokter.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.bookingdokter.app.database.DatabaseHelper;
import com.bookingdokter.app.models.Specialty;
import java.util.ArrayList;
import java.util.List;

public class SpecialtyRepository {
    private final DatabaseHelper dbHelper;

    public SpecialtyRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Specialty> getAllSpecialties(boolean activeOnly) {
        List<Specialty> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = activeOnly ? "is_active = 1" : null;
        Cursor cursor = db.query("specialties", null, selection, null, null, null, "specialty_id ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Specialty s = new Specialty();
                s.setSpecialtyId(cursor.getInt(cursor.getColumnIndexOrThrow("specialty_id")));
                s.setSpecialtyName(cursor.getString(cursor.getColumnIndexOrThrow("specialty_name")));
                s.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                s.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")));
                list.add(s);
            }
            cursor.close();
        }
        return list;
    }

    public int getActiveSpecialtyCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM specialties WHERE is_active = 1", null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public long insertSpecialty(String name, String description) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("specialty_name", name.trim().toUpperCase());
        values.put("description", description.trim());
        values.put("is_active", 1);
        return db.insert("specialties", null, values);
    }

    public int updateSpecialty(int specialtyId, String name, String description, int isActive) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("specialty_name", name.trim().toUpperCase());
        values.put("description", description.trim());
        values.put("is_active", isActive);
        return db.update("specialties", values, "specialty_id = ?", new String[]{String.valueOf(specialtyId)});
    }
}