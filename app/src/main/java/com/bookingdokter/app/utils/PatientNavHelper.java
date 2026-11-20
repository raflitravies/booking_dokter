package com.bookingdokter.app.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.bookingdokter.app.R;
import com.bookingdokter.app.activities.auth.LoginActivity;
import com.bookingdokter.app.activities.patient.BookingHistoryActivity;
import com.bookingdokter.app.activities.patient.DoctorListActivity;
import com.bookingdokter.app.activities.patient.PatientHomeActivity;

public class PatientNavHelper {

    public static void setupBottomNav(Activity activity, String activeTab) {
        LinearLayout navHome = activity.findViewById(R.id.navItemHome);
        LinearLayout navDoctors = activity.findViewById(R.id.navItemDoctors);
        LinearLayout navBookings = activity.findViewById(R.id.navItemBookings);
        LinearLayout navLogout = activity.findViewById(R.id.navItemLogout);

        ImageView ivHome = activity.findViewById(R.id.ivNavHome);
        ImageView ivDoctors = activity.findViewById(R.id.ivNavDoctors);
        ImageView ivBookings = activity.findViewById(R.id.ivNavBookings);

        TextView tvHome = activity.findViewById(R.id.tvNavHome);
        TextView tvDoctors = activity.findViewById(R.id.tvNavDoctors);
        TextView tvBookings = activity.findViewById(R.id.tvNavBookings);

        int activeColor = ContextCompat.getColor(activity, R.color.primary_blue);
        int inactiveColor = ContextCompat.getColor(activity, R.color.text_secondary);

        ivHome.setColorFilter(inactiveColor);
        ivDoctors.setColorFilter(inactiveColor);
        ivBookings.setColorFilter(inactiveColor);
        tvHome.setTextColor(inactiveColor);
        tvDoctors.setTextColor(inactiveColor);
        tvBookings.setTextColor(inactiveColor);

        if ("HOME".equals(activeTab)) {
            ivHome.setColorFilter(activeColor);
            tvHome.setTextColor(activeColor);
            tvHome.setTypeface(null, Typeface.BOLD);
        } else if ("DOCTORS".equals(activeTab)) {
            ivDoctors.setColorFilter(activeColor);
            tvDoctors.setTextColor(activeColor);
            tvDoctors.setTypeface(null, Typeface.BOLD);
        } else if ("BOOKINGS".equals(activeTab)) {
            ivBookings.setColorFilter(activeColor);
            tvBookings.setTextColor(activeColor);
            tvBookings.setTypeface(null, Typeface.BOLD);
        }

        navHome.setOnClickListener(v -> {
            if (!"HOME".equals(activeTab)) {
                Intent intent = new Intent(activity, PatientHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        navDoctors.setOnClickListener(v -> {
            if (!"DOCTORS".equals(activeTab)) {
                Intent intent = new Intent(activity, DoctorListActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        navBookings.setOnClickListener(v -> {
            if (!"BOOKINGS".equals(activeTab)) {
                Intent intent = new Intent(activity, BookingHistoryActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        navLogout.setOnClickListener(v -> new AlertDialog.Builder(activity)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    new SessionManager(activity).logout();
                    Intent intent = new Intent(activity, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                    activity.finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }
}