package com.bookingdokter.app.utils;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DateTimeUtils {

    public static String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                .format(Calendar.getInstance().getTime());
    }

    public static String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(Calendar.getInstance().getTime());
    }

    public static boolean isPastDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date inputDate = sdf.parse(dateStr);
            Date today = sdf.parse(getTodayDate());
            return inputDate != null && today != null && inputDate.before(today);
        } catch (ParseException e) {
            return true;
        }
    }

    public static int timeToMinutes(String timeStr) {
        String[] parts = timeStr.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return (hours * 60) + minutes;
    }

    public static String minutesToTime(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        return String.format(Locale.US, "%02d:%02d", hours, minutes);
    }

    public static List<String> generateSlots(String startTime, String endTime, int slotDuration) {
        List<String> slots = new ArrayList<>();
        if (slotDuration <= 0) return slots;

        int start = timeToMinutes(startTime);
        int end = timeToMinutes(endTime);

        for (int current = start; current + slotDuration <= end; current += slotDuration) {
            slots.add(minutesToTime(current));
        }
        return slots;
    }

    public static String formatDisplayDate(String dateStr) {
        try {
            SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat outFmt = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US);
            Date date = inFmt.parse(dateStr);
            return date != null ? outFmt.format(date) : dateStr;
        } catch (ParseException e) {
            return dateStr;
        }
    }

    public static String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + format.format(amount);
    }
}