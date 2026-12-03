package com.example.medicare.utils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Util {
    public static final Locale EN = Locale.ENGLISH;

    // =========================================================================
    // Date & Time Formatting
    // =========================================================================
    public static String iso(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
    }

    public static String today() {
        return iso(new Date());
    }

    public static String addDays(int n) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, n);
        return iso(c.getTime());
    }

    public static Date parse(String iso) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
        } catch (Exception e) {
            return new Date();
        }
    }

    public static String fmtDate(String iso) {
        return new SimpleDateFormat("EEEE, d MMMM yyyy", EN).format(parse(iso));
    }

    public static String dayName(String iso) {
        return new SimpleDateFormat("EEE", EN).format(parse(iso));
    }

    public static String dayNum(String iso) {
        return new SimpleDateFormat("d", EN).format(parse(iso));
    }

    public static String monthYear(String iso) {
        return new SimpleDateFormat("MMMM yyyy", EN).format(parse(iso));
    }

    public static String fmtNotif(long ts) {
        Date d = new Date(ts);
        String j = new SimpleDateFormat("HH.mm", EN).format(d);
        String k = iso(d);
        if (k.equals(today())) return "Today, " + j;
        if (k.equals(addDays(-1))) return "Yesterday, " + j;
        return new SimpleDateFormat("d MMM yyyy", EN).format(d) + ", " + j;
    }

    public static boolean isToday(long ts) {
        return iso(new Date(ts)).equals(today());
    }

    public static String shortDate(long ts) {
        return new SimpleDateFormat("d MMM", EN).format(new Date(ts));
    }

    // =========================================================================
    // Schedule & Validation Helpers
    // =========================================================================
    /** Patients can only cancel at least 2 hours before the visit starts. */
    public static boolean canCancel(String date, String slot) {
        Matcher m = Pattern.compile("(\\d{1,2})[:.](\\d{2})").matcher(slot);
        Calendar st = Calendar.getInstance();
        st.setTime(parse(date));
        boolean ok = m.find();
        st.set(Calendar.HOUR_OF_DAY, ok ? Integer.parseInt(m.group(1)) : 0);
        st.set(Calendar.MINUTE, ok ? Integer.parseInt(m.group(2)) : 0);
        st.set(Calendar.SECOND, 0);
        return st.getTimeInMillis() - System.currentTimeMillis() >= 2L * 60 * 60 * 1000;
    }

    public static boolean isPast(String date, String slot) {
        int c = date.compareTo(today());
        if (c < 0) return true;
        if (c > 0) return false;
        Matcher m = Pattern.compile("(\\d{1,2})[:.](\\d{2})").matcher(slot);
        if (!m.find()) return false;
        Calendar n = Calendar.getInstance();
        int now = n.get(Calendar.HOUR_OF_DAY) * 60 + n.get(Calendar.MINUTE);
        return now >= Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
    }

    // =========================================================================
    // Currency & Label Helpers
    // =========================================================================
    public static String rupiah(int v) {
        return "Rp " + NumberFormat.getInstance(EN).format(v);
    }

    public static String painLabel(int n) {
        return n <= 3 ? "Mild" : n <= 6 ? "Moderate" : n <= 8 ? "Severe" : "Very Severe";
    }
}