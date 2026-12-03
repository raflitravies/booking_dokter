package com.example.medicare.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.medicare.R;
import com.example.medicare.activities.auth.LoginActivity;
import com.example.medicare.database.DatabaseHelper;
import com.example.medicare.database.Models;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Reminder before the payment deadline, and background auto-cancel after it. */
public class PayReceiver extends BroadcastReceiver {
    private static final String CH = "payment";
    private static final long REMIND_BEFORE_MS = 15L * 60 * 1000;

    public static void schedule(Context c, int bookingId, long deadline) {
        if (deadline <= 0) return;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        long now = System.currentTimeMillis();
        long remindAt = deadline - REMIND_BEFORE_MS;
        if (remindAt > now) {
            am.set(AlarmManager.RTC_WAKEUP, remindAt, pi(c, bookingId, "remind"));
        }
        am.set(AlarmManager.RTC_WAKEUP, deadline + 60_000L, pi(c, bookingId, "expire"));
    }

    private static PendingIntent pi(Context c, int id, String type) {
        Intent i = new Intent(c, PayReceiver.class);
        i.putExtra("booking_id", id);
        i.putExtra("type", type);
        int code = id * 2 + ("expire".equals(type) ? 1 : 0);
        return PendingIntent.getBroadcast(
                c,
                code,
                i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
    }

    @Override
    public void onReceive(Context ctx, Intent in) {
        int id = in.getIntExtra("booking_id", -1);
        String type = in.getStringExtra("type");
        DatabaseHelper db = new DatabaseHelper(ctx);
        Models.Booking b = db.getBooking(id);
        if (b == null) return;

        if ("remind".equals(type)) {
            if (!"Pending".equals(b.status) || !"Unpaid".equals(b.payStatus)) return;
            String t = new SimpleDateFormat("HH:mm", Util.EN).format(new Date(b.payDeadline));
            String msg = "Reminder: pay your booking with " + b.doctorName + " before " + t + ", or it will be cancelled.";
            db.notify(String.valueOf(b.userId), msg);
            show(ctx, id * 2, "Payment reminder", msg);
        } else {
            boolean was = "Unpaid".equals(b.payStatus) && "Pending".equals(b.status);
            db.expireUnpaid();
            Models.Booking a = db.getBooking(id);
            if (was && a != null && "Expired".equals(a.payStatus)) {
                show(ctx, id * 2 + 1, "Booking cancelled",
                        "Your booking with " + a.doctorName + " was cancelled because payment was not completed in time.");
            }
        }
    }

    private void show(Context ctx, int nid, String title, String text) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(ctx, "android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CH, "Payments", NotificationManager.IMPORTANCE_DEFAULT));
        }

        PendingIntent open = PendingIntent.getActivity(
                ctx,
                nid,
                new Intent(ctx, LoginActivity.class),
                PendingIntent.FLAG_IMMUTABLE
        );

        nm.notify(nid, new NotificationCompat.Builder(ctx, CH)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build());
    }
}