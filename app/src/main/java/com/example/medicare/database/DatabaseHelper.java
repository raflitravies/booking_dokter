package com.example.medicare.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.medicare.utils.Util;

import java.io.File;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String SLOTS = "09:00 - 12:00,13:00 - 15:00,18:00 - 20:00";
    public static final long PAY_WINDOW_MS = 60L * 60 * 1000;
    private static final String LIVE = "status NOT IN ('Cancelled','Rejected')";

    public long lastBookingId = -1;

    public DatabaseHelper(Context c) {
        super(c, "dokterku.db", null, 7);
    }

    // =========================================================================
    // Schema Creation & Migration
    // =========================================================================
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT UNIQUE, password TEXT, phone TEXT, gender TEXT, blood TEXT, age INTEGER, role TEXT DEFAULT 'user')");
        db.execSQL("CREATE TABLE doctors(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, spec TEXT, poli TEXT, rs TEXT, rating REAL, reviews INTEGER, exp INTEGER, fee INTEGER, quota_max INTEGER, quota_used INTEGER, active INTEGER, slots TEXT, gender TEXT DEFAULT 'L')");
        db.execSQL("CREATE TABLE bookings(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, doctor_id INTEGER, date TEXT, time TEXT, patient TEXT, visit TEXT, symptoms TEXT, pain INTEGER, payment TEXT, status TEXT, created INTEGER, pay_status TEXT, pay_phone TEXT, pay_deadline INTEGER, pay_sender TEXT, pay_proof TEXT, fee INTEGER, pay_note TEXT)");
        db.execSQL("CREATE TABLE notifs(id INTEGER PRIMARY KEY AUTOINCREMENT, target TEXT, text TEXT, ts INTEGER, is_read INTEGER DEFAULT 0)");

        ContentValues a = new ContentValues();
        a.put("name", "Admin");
        a.put("email", "admin@dokterku.com");
        a.put("password", hash("admin123"));
        a.put("role", "admin");
        db.insert("users", null, a);

        String rs = "Mitra Sehat Hospital, Jakarta";
        seed(db, "Dr. Andi Pratama, Sp.JP", "Cardiovascular Specialist", "Cardiology", rs, 5.0, 128, 8, 250000, 20, 15, 1, "L");
        seed(db, "Dr. Sarah Amelia, Sp.A", "Pediatrician", "Pediatrics", rs, 4.9, 95, 6, 200000, 15, 8, 1, "P");
        seed(db, "Dr. Budi Santoso, Sp.M", "Ophthalmologist", "Ophthalmology", rs, 4.8, 112, 12, 230000, 15, 0, 0, "L");
        seed(db, "Dr. Citra Dewi, Sp.S", "Neurologist", "Neurology", rs, 5.0, 84, 9, 260000, 15, 12, 1, "P");
        seed(db, "Dr. Aliyah Putri, Sp.KG", "Conservative Dentistry Specialist", "Dentistry", "Healthy Dental Clinic, Jakarta", 4.9, 60, 7, 180000, 20, 5, 1, "P");
        seed(db, "Dr. Rina Wulandari", "General Practitioner", "General", rs, 4.7, 200, 5, 120000, 25, 5, 1, "P");
    }

    private void seed(SQLiteDatabase db, String n, String s, String p, String rs, double rt, int rv, int ex, int fee, int max, int used, int act, String gender) {
        ContentValues v = new ContentValues();
        v.put("name", n);
        v.put("spec", s);
        v.put("poli", p);
        v.put("rs", rs);
        v.put("rating", rt);
        v.put("reviews", rv);
        v.put("exp", ex);
        v.put("fee", fee);
        v.put("quota_max", max);
        v.put("quota_used", used);
        v.put("active", act);
        v.put("slots", SLOTS);
        v.put("gender", gender);
        db.insert("doctors", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            try { db.execSQL("ALTER TABLE users ADD COLUMN phone TEXT"); } catch (Exception ignored) {}
        }
        if (oldVersion < 4) {
            try { db.execSQL("ALTER TABLE doctors ADD COLUMN gender TEXT DEFAULT 'L'"); } catch (Exception ignored) {}
            for (String n : new String[]{"Dr. Sarah Amelia, Sp.A", "Dr. Citra Dewi, Sp.S", "Dr. Aliyah Putri, Sp.KG", "Dr. Rina Wulandari"}) {
                db.execSQL("UPDATE doctors SET gender='P' WHERE name=?", new Object[]{n});
            }
        }
        if (oldVersion < 7) {
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN fee INTEGER"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_note TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("UPDATE bookings SET fee=(SELECT fee FROM doctors WHERE doctors.id=bookings.doctor_id) WHERE fee IS NULL"); } catch (Exception ignored) {}
        }
        if (oldVersion < 6) {
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_deadline INTEGER"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_sender TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_proof TEXT"); } catch (Exception ignored) {}
        }
        if (oldVersion < 5) {
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_status TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE bookings ADD COLUMN pay_phone TEXT"); } catch (Exception ignored) {}
        }
    }

    // =========================================================================
    // Internal Utilities
    // =========================================================================
    public static String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return s;
        }
    }

    private int scalar(String sql, String... args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        int r = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return r;
    }

    // =========================================================================
    // User Authentication & Profile Queries
    // =========================================================================
    public boolean register(String name, String email, String pass, String gender, String blood, int age) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email.toLowerCase());
        v.put("password", hash(pass));
        v.put("gender", gender);
        v.put("blood", blood);
        v.put("age", age);
        v.put("role", "user");
        return getWritableDatabase().insert("users", null, v) != -1;
    }

    public String[] login(String email, String pass) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,role FROM users WHERE email=? AND password=?",
                new String[]{email.toLowerCase(), hash(pass)}
        );
        String[] r = c.moveToFirst() ? new String[]{c.getString(0), c.getString(1), c.getString(2)} : null;
        c.close();
        return r;
    }

    public Models.User getUser(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, email, phone, gender, blood, age, role FROM users WHERE id=?",
                new String[]{String.valueOf(id)}
        );
        Models.User u = null;
        if (c.moveToFirst()) {
            u = new Models.User();
            u.id = c.getInt(0);
            u.name = c.getString(1);
            u.email = c.getString(2);
            u.phone = c.getString(3);
            u.gender = c.getString(4);
            u.blood = c.getString(5);
            u.age = c.getInt(6);
            u.role = c.getString(7);
        }
        c.close();
        return u;
    }

    public boolean updateUser(int id, String name, String email, String phone, String pass) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email.toLowerCase());
        v.put("phone", phone);
        if (pass != null && !pass.trim().isEmpty()) {
            v.put("password", hash(pass));
        }
        try {
            return getWritableDatabase().update("users", v, "id=?", new String[]{String.valueOf(id)}) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    // =========================================================================
    // Doctor CRUD & Schedule Queries
    // =========================================================================
    private Models.Doctor toDoctor(Cursor c) {
        Models.Doctor d = new Models.Doctor();
        d.id = c.getInt(c.getColumnIndexOrThrow("id"));
        d.name = c.getString(c.getColumnIndexOrThrow("name"));
        d.spec = c.getString(c.getColumnIndexOrThrow("spec"));
        d.poli = c.getString(c.getColumnIndexOrThrow("poli"));
        d.rs = c.getString(c.getColumnIndexOrThrow("rs"));
        d.rating = c.getDouble(c.getColumnIndexOrThrow("rating"));
        d.reviews = c.getInt(c.getColumnIndexOrThrow("reviews"));
        d.exp = c.getInt(c.getColumnIndexOrThrow("exp"));
        d.fee = c.getInt(c.getColumnIndexOrThrow("fee"));
        d.quotaMax = c.getInt(c.getColumnIndexOrThrow("quota_max"));
        d.quotaUsed = c.getInt(c.getColumnIndexOrThrow("quota_used"));
        d.active = c.getInt(c.getColumnIndexOrThrow("active")) == 1;
        String g = c.getString(c.getColumnIndexOrThrow("gender"));
        d.gender = "P".equals(g) ? "P" : "L";
        for (String s : c.getString(c.getColumnIndexOrThrow("slots")).split(",")) {
            if (!s.trim().isEmpty()) d.slots.add(s.trim());
        }
        return d;
    }

    public List<Models.Doctor> getDoctors(String q, String poli) {
        List<Models.Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE (name LIKE ? OR poli LIKE ? OR spec LIKE ?)";
        List<String> args = new ArrayList<>(Arrays.asList("%" + q + "%", "%" + q + "%", "%" + q + "%"));
        if (!"All".equals(poli)) {
            sql += " AND poli=?";
            args.add(poli);
        }
        Cursor c = getReadableDatabase().rawQuery(sql + " ORDER BY id", args.toArray(new String[0]));
        while (c.moveToNext()) list.add(toDoctor(c));
        c.close();
        return list;
    }

    public Models.Doctor getDoctor(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM doctors WHERE id=?", new String[]{String.valueOf(id)});
        Models.Doctor d = c.moveToFirst() ? toDoctor(c) : null;
        c.close();
        return d;
    }

    public void saveDoctor(int id, String name, String spec, String poli, String rs, int fee, int quota, String gender) {
        SQLiteDatabase db = getWritableDatabase();
        if (id == 0) {
            seed(db, name, spec, poli, rs, 5.0, 0, 1, fee, quota, 0, 1, gender);
            return;
        }
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("spec", spec);
        v.put("poli", poli);
        v.put("rs", rs);
        v.put("fee", fee);
        v.put("quota_max", quota);
        v.put("gender", gender);
        db.update("doctors", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void setSchedule(int id, boolean active, String slotsCsv) {
        ContentValues v = new ContentValues();
        v.put("active", active ? 1 : 0);
        v.put("slots", slotsCsv);
        getWritableDatabase().update("doctors", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteDoctor(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("bookings", "doctor_id=?", new String[]{String.valueOf(id)});
        db.delete("doctors", "id=?", new String[]{String.valueOf(id)});
    }

    public boolean isTaken(int did, String date, String time) {
        return scalar("SELECT COUNT(*) FROM bookings WHERE doctor_id=? AND date=? AND time=? AND " + LIVE,
                String.valueOf(did), date, time) > 0;
    }

    public boolean unavailable(int did, String date, String time) {
        return Util.isPast(date, time) || isTaken(did, date, time);
    }

    public int freeSlots(String date, int did) {
        int n = 0;
        for (Models.Doctor d : getDoctors("", "All")) {
            if (!d.active || (did > 0 && d.id != did)) continue;
            for (String s : d.slots) {
                if (!unavailable(d.id, date, s)) n++;
            }
        }
        return n;
    }

    // =========================================================================
    // Booking & Payment Lifecycle
    // =========================================================================
    public int addBooking(int uid, int did, String date, String time, String patient, String visit,
                          String symptoms, int pain, String payment) {
        return addBooking(uid, did, date, time, patient, visit, symptoms, pain, payment, "");
    }

    public int addBooking(int uid, int did, String date, String time, String patient, String visit,
                          String symptoms, int pain, String payment, String payPhone) {
        Models.Doctor d = getDoctor(did);
        if (d == null || !d.active || d.full()) return 3;
        if (Util.isPast(date, time)) return 2;
        if (isTaken(did, date, time)) return 1;

        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", uid);
        v.put("doctor_id", did);
        v.put("date", date);
        v.put("time", time);
        v.put("patient", patient);
        v.put("visit", visit);
        v.put("symptoms", symptoms);
        v.put("pain", pain);
        v.put("payment", payment);
        v.put("status", "Pending");
        v.put("created", System.currentTimeMillis());

        String ps = payment.startsWith("General (E-Wallet") || payment.startsWith("General (Virtual Account") ? "Unpaid"
                : payment.startsWith("General") ? "Pay at Hospital" : "Covered";
        v.put("fee", d.fee);
        v.put("pay_status", ps);
        v.put("pay_phone", payPhone == null ? "" : payPhone);
        v.put("pay_deadline", "Unpaid".equals(ps) ? System.currentTimeMillis() + PAY_WINDOW_MS : 0);

        lastBookingId = db.insert("bookings", null, v);
        db.execSQL("UPDATE doctors SET quota_used = quota_used + 1 WHERE id=?", new Object[]{did});
        notify("admin", "New booking from " + patient + " — " + d.name + ", " + Util.fmtDate(date) + " " + time);
        return 0;
    }

    public List<Models.Booking> getBookings(Integer uid) {
        List<Models.Booking> list = new ArrayList<>();
        String sql = "SELECT b.id,b.user_id,b.doctor_id,b.date,b.time,b.patient,b.visit,b.symptoms,b.pain,b.payment,b.status," +
                "d.name,d.spec,d.rs,u.gender,u.age,d.gender,b.pay_status,b.pay_phone,u.phone,b.pay_deadline,b.pay_sender,b.pay_proof,b.fee,b.pay_note FROM bookings b LEFT JOIN doctors d ON d.id=b.doctor_id " +
                "LEFT JOIN users u ON u.id=b.user_id" + (uid != null ? " WHERE b.user_id=?" : "") + " ORDER BY b.id DESC";
        Cursor c = getReadableDatabase().rawQuery(sql, uid != null ? new String[]{String.valueOf(uid)} : null);
        while (c.moveToNext()) {
            Models.Booking b = new Models.Booking();
            b.id = c.getInt(0);
            b.userId = c.getInt(1);
            b.doctorId = c.getInt(2);
            b.date = c.getString(3);
            b.time = c.getString(4);
            b.patient = c.getString(5);
            b.visit = c.getString(6);
            b.symptoms = c.getString(7);
            b.pain = c.getInt(8);
            b.payment = c.getString(9);
            b.status = c.getString(10);
            b.doctorName = c.getString(11) == null ? "(doctor removed)" : c.getString(11);
            b.spec = c.getString(12) == null ? "" : c.getString(12);
            b.rs = c.getString(13) == null ? "" : c.getString(13);
            b.gender = c.getString(14) == null ? "" : c.getString(14);
            b.age = c.getInt(15);
            b.doctorGender = "P".equals(c.getString(16)) ? "P" : "L";
            b.payStatus = c.getString(17) == null ? "" : c.getString(17);
            b.payPhone = c.getString(18) == null ? "" : c.getString(18);
            b.userPhone = c.getString(19) == null ? "" : c.getString(19);
            b.payDeadline = c.getLong(20);
            b.paySender = c.getString(21) == null ? "" : c.getString(21);
            b.payProof = c.getString(22) == null ? "" : c.getString(22);
            b.fee = c.getInt(23);
            b.payNote = c.getString(24) == null ? "" : c.getString(24);
            list.add(b);
        }
        c.close();
        return list;
    }

    public Models.Booking getBooking(int id) {
        for (Models.Booking b : getBookings(null)) {
            if (b.id == id) return b;
        }
        return null;
    }

    public boolean markPaymentSent(int id, String sender, String proofPath) {
        expireUnpaid();
        Models.Booking b = getBooking(id);
        if (b == null || !"Pending".equals(b.status) || !"Unpaid".equals(b.payStatus)) return false;
        ContentValues v = new ContentValues();
        v.put("pay_status", "Waiting Verification");
        v.put("pay_note", "");
        v.put("pay_sender", sender);
        v.put("pay_proof", proofPath == null ? "" : proofPath);
        getWritableDatabase().update("bookings", v, "id=?", new String[]{String.valueOf(id)});
        notify("admin", b.patient + " sent a payment (" + b.payment + ") from " + sender + ", phone " + b.contactPhone() + ". Please verify.");
        return true;
    }

    /** Admin rejects only the payment proof; the patient can pay again before the (extended) deadline. */
    public void rejectPayment(int id, String reason) {
        Models.Booking b = getBooking(id);
        if (b == null || !"Pending".equals(b.status) || !"Waiting Verification".equals(b.payStatus)) return;
        if (!b.payProof.isEmpty()) new File(b.payProof).delete();
        String why = reason == null || reason.trim().isEmpty() ? "No reason provided" : reason.trim();
        long dl = Math.max(b.payDeadline, System.currentTimeMillis() + 30L * 60 * 1000);
        ContentValues v = new ContentValues();
        v.put("pay_status", "Unpaid");
        v.put("pay_sender", "");
        v.put("pay_proof", "");
        v.put("pay_note", why);
        v.put("pay_deadline", dl);
        getWritableDatabase().update("bookings", v, "id=?", new String[]{String.valueOf(id)});
        notify(String.valueOf(b.userId), "Your payment for " + b.doctorName + " was rejected: " + why + ". Please pay again before "
                + new SimpleDateFormat("HH:mm, d MMM", Util.EN).format(new Date(dl)) + ".");
    }

    public void refundDone(int id) {
        Models.Booking b = getBooking(id);
        if (b == null || !"Refund Pending".equals(b.payStatus)) return;
        getWritableDatabase().execSQL("UPDATE bookings SET pay_status='Refunded' WHERE id=?", new Object[]{id});
        notify(String.valueOf(b.userId), "Your refund for " + b.doctorName + " (" + Util.fmtDate(b.date) + " " + b.time + ") has been processed.");
    }

    /** Cancel online-pay bookings that were not paid within the payment window. */
    public void expireUnpaid() {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT b.id,b.user_id,b.doctor_id,b.patient,d.name FROM bookings b LEFT JOIN doctors d ON d.id=b.doctor_id " +
                        "WHERE b.status='Pending' AND b.pay_status='Unpaid' AND b.pay_deadline>0 AND b.pay_deadline<?",
                new String[]{String.valueOf(System.currentTimeMillis())});
        List<Object[]> rows = new ArrayList<>();
        while (c.moveToNext()) rows.add(new Object[]{c.getInt(0), c.getInt(1), c.getInt(2), c.getString(3), c.getString(4)});
        c.close();
        for (Object[] r : rows) {
            int id = (Integer) r[0];
            int uid = (Integer) r[1];
            int did = (Integer) r[2];
            String doc = r[4] == null ? "doctor" : (String) r[4];
            db.execSQL("UPDATE bookings SET status='Cancelled', pay_status='Expired' WHERE id=?", new Object[]{id});
            db.execSQL("UPDATE doctors SET quota_used = quota_used - 1 WHERE id=? AND quota_used > 0", new Object[]{did});
            notify(String.valueOf(uid), "Your booking with " + doc + " was cancelled because payment was not completed within 1 hour.");
            notify("admin", r[3] + "'s booking with " + doc + " was auto-cancelled (payment expired).");
        }
    }

    public void verifyPayment(int id) {
        Models.Booking b = getBooking(id);
        if (b == null || !"Waiting Verification".equals(b.payStatus)) return;
        getWritableDatabase().execSQL("UPDATE bookings SET pay_status='Paid' WHERE id=?", new Object[]{id});
        notify(String.valueOf(b.userId), "Your payment for " + b.doctorName + " (" + Util.fmtDate(b.date) + " " + b.time + ") has been verified.");
    }

    public void setStatus(int id, String status, boolean byAdmin) {
        setStatus(id, status, byAdmin, null);
    }

    public void setStatus(int id, String status, boolean byAdmin, String reason) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT b.user_id,b.doctor_id,b.date,b.time,b.patient,b.status,d.name,b.pay_status FROM bookings b " +
                "LEFT JOIN doctors d ON d.id=b.doctor_id WHERE b.id=?", new String[]{String.valueOf(id)});
        if (c.moveToFirst() && !byAdmin && "Cancelled".equals(status) && !Util.canCancel(c.getString(2), c.getString(3))) {
            c.close();
            return;
        }
        if (c.moveToFirst() && ("Pending".equals(c.getString(5)) || ("Confirmed".equals(c.getString(5)) && "Cancelled".equals(status)))) {
            int uid = c.getInt(0);
            int did = c.getInt(1);
            String info = (c.getString(6) == null ? "doctor" : c.getString(6)) + " (" + Util.fmtDate(c.getString(2)) + " " + c.getString(3) + ")";
            String patient = c.getString(4);
            db.execSQL("UPDATE bookings SET status=? WHERE id=?", new Object[]{status, id});
            String oldPay = c.getString(7) == null ? "" : c.getString(7);
            if (!"Confirmed".equals(status) && ("Waiting Verification".equals(oldPay) || "Paid".equals(oldPay))) {
                db.execSQL("UPDATE bookings SET pay_status='Refund Pending' WHERE id=?", new Object[]{id});
                if (byAdmin) notify(String.valueOf(uid), "Your payment for " + info + " will be refunded by the admin.");
                else notify("admin", patient + " cancelled " + info + " and needs a refund.");
            }
            if (!"Confirmed".equals(status)) {
                db.execSQL("UPDATE doctors SET quota_used = quota_used - 1 WHERE id=? AND quota_used > 0", new Object[]{did});
            }
            if (byAdmin) {
                if ("Confirmed".equals(status)) {
                    notify(String.valueOf(uid), "Your booking with " + info + " has been Confirmed.");
                } else {
                    notify(String.valueOf(uid), "Your booking with " + info + " Rejected. Reason: " + (reason != null && !reason.trim().isEmpty() ? reason : "No reason provided"));
                }
            } else {
                notify("admin", patient + " cancelled booking with " + info);
            }
        }
        c.close();
    }

    // =========================================================================
    // Notifications
    // =========================================================================
    public void notify(String target, String text) {
        ContentValues v = new ContentValues();
        v.put("target", target);
        v.put("text", text);
        v.put("ts", System.currentTimeMillis());
        getWritableDatabase().insert("notifs", null, v);
    }

    public int unread(String target) {
        return scalar("SELECT COUNT(*) FROM notifs WHERE target=? AND is_read=0", target);
    }

    public List<Models.Notif> getNotifs(String target) {
        List<Models.Notif> l = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT id,text,ts,is_read FROM notifs WHERE target=? ORDER BY ts DESC", new String[]{target});
        while (c.moveToNext()) {
            Models.Notif n = new Models.Notif();
            n.id = c.getInt(0);
            n.text = c.getString(1);
            n.ts = c.getLong(2);
            n.read = c.getInt(3) == 1;
            l.add(n);
        }
        c.close();
        return l;
    }

    public void markAllRead(String target) {
        getWritableDatabase().execSQL("UPDATE notifs SET is_read=1 WHERE target=?", new Object[]{target});
    }

    // =========================================================================
    // Dashboard Statistics & Analytics
    // =========================================================================
    public int countPayToVerify() { return scalar("SELECT COUNT(*) FROM bookings WHERE status='Pending' AND pay_status='Waiting Verification'"); }
    public int countRefundPending() { return scalar("SELECT COUNT(*) FROM bookings WHERE pay_status='Refund Pending'"); }
    public int countToday() { return scalar("SELECT COUNT(*) FROM bookings WHERE date=? AND " + LIVE, Util.today()); }
    public int countPending() { return scalar("SELECT COUNT(*) FROM bookings WHERE status='Pending'"); }
    public int countTotalBookings() { return scalar("SELECT COUNT(*) FROM bookings"); }
    public int countConfirmed() { return scalar("SELECT COUNT(*) FROM bookings WHERE status='Confirmed'"); }
    public int countRejected() { return scalar("SELECT COUNT(*) FROM bookings WHERE status='Rejected'"); }
    public int countActiveDoctors() { return scalar("SELECT COUNT(*) FROM doctors WHERE active=1"); }
    public int countDoctors() { return scalar("SELECT COUNT(*) FROM doctors"); }
    public int countPoli() { return scalar("SELECT COUNT(DISTINCT poli) FROM doctors"); }

    public int[] bookingsPerDay(int days) {
        int[] r = new int[days];
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_MONTH, -(days - 1));
        for (int i = 0; i < days; i++) {
            long from = c.getTimeInMillis();
            c.add(Calendar.DAY_OF_MONTH, 1);
            long to = c.getTimeInMillis();
            r[i] = scalar("SELECT COUNT(*) FROM bookings WHERE created>=? AND created<?",
                    String.valueOf(from), String.valueOf(to));
        }
        return r;
    }

    public int countCreated(String status, long from, long to) {
        if (status == null) {
            return scalar("SELECT COUNT(*) FROM bookings WHERE created>=? AND created<?", String.valueOf(from), String.valueOf(to));
        }
        return scalar("SELECT COUNT(*) FROM bookings WHERE status=? AND created>=? AND created<?", status, String.valueOf(from), String.valueOf(to));
    }
}