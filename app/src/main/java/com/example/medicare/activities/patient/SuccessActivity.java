package com.example.medicare.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;

import com.example.medicare.R;
import com.example.medicare.database.Models;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

/** Shown after a booking is submitted (and, for online pay, after the payment is sent). */
public class SuccessActivity extends BaseActivity {

    private void go(Class<?> to) {
        Intent i = new Intent(this, to);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    @Override
    protected void onCreate(Bundle bn) {
        super.onCreate(bn);
        if (!requireLogin()) return;
        final Models.Booking b = db.getBooking(getIntent().getIntExtra("booking_id", -1));
        if (b == null) {
            go(HomeActivity.class);
            return;
        }
        final Models.Doctor d = db.getDoctor(b.doctorId);
        if (d == null) {
            go(HomeActivity.class);
            return;
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                go(HistoryActivity.class);
            }
        });
        page("MediCare", null, HomeActivity.class, -1);

        boolean verifying = "Waiting Verification".equals(b.payStatus);
        String headline = verifying ? "Payment Sent" : "Booking Submitted";
        String sub = verifying
                ? "Thank you! Your payment is being checked. Please wait for admin confirmation."
                : "Your booking is waiting for admin confirmation. You will get a notification once it is confirmed.";

        LinearLayout hero = Ui.card(this);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView ck = Ui.tv(this, "✓", 40, 0xFFFFFFFF, true);
        ck.setGravity(Gravity.CENTER);
        ck.setBackground(Ui.oval(0xFF2F9E61));
        ck.setLayoutParams(Ui.lp(this, 76, 76, 0, 6, 0, 10));
        hero.addView(ck);

        TextView h = Ui.tv(this, headline, 22, Ui.TX, true);
        h.setGravity(Gravity.CENTER);
        hero.addView(h);

        TextView s = Ui.tv(this, sub, 13, Ui.SEC, false);
        s.setGravity(Gravity.CENTER);
        s.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 6, 0, 10));
        hero.addView(s);
        hero.addView(Ui.tag(this, "●  Waiting for admin confirmation", 3));
        content.addView(hero);

        content.addView(SummaryActivity.doctorCard(this, d, "Verified", 1));

        LinearLayout c2 = Ui.card(this);
        TextView t2 = Ui.tv(this, "Booking Details", 19, Ui.TX, true);
        t2.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 6));
        c2.addView(t2);
        c2.addView(infoLine(R.drawable.ic_event, Util.fmtDate(b.date) + " • " + b.time.replace(" - ", " – ")));
        c2.addView(infoLine(R.drawable.ic_pin, d.rs));
        c2.addView(infoLine(R.drawable.ic_person, "Patient: " + b.patient));
        c2.addView(infoLine(R.drawable.ic_list, "Type: " + b.visit));
        c2.addView(infoLine(R.drawable.ic_wallet, "Payment: " + b.payment));
        if (!b.payStatus.isEmpty()) {
            c2.addView(infoLine(R.drawable.ic_check, "Payment status: " + b.payStatus));
        }
        c2.addView(infoLine(R.drawable.ic_wallet, "Fee: " + Util.rupiah(b.fee > 0 ? b.fee : d.fee)));
        content.addView(c2);

        MaterialButton detail = Ui.btn(this, "View My Appointments", 0);
        MaterialButton home = Ui.btn(this, "Back to Home", 1);
        detail.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 14, 0, 4));
        home.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 8));
        detail.setOnClickListener(v -> go(HistoryActivity.class));
        home.setOnClickListener(v -> go(HomeActivity.class));
        content.addView(detail);
        content.addView(home);
    }
}