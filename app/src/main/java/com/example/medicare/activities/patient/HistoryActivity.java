package com.example.medicare.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;

import com.example.medicare.database.Models;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HistoryActivity extends BaseActivity {
    private String tab = "All";
    private LinearLayout tabsRow;
    private LinearLayout listHolder;

    private boolean match(Models.Booking b, String t) {
        return "All".equals(t) || b.status.equals(t)
                || ("Cancelled".equals(t) && ("Cancelled".equals(b.status) || "Rejected".equals(b.status)));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        page("MediCare", "Booking History", Void.class, 1);

        if (getIntent().getBooleanExtra("from_booking", false)) {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    Intent h = new Intent(HistoryActivity.this, HomeActivity.class);
                    h.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(h);
                }
            });
        }

        tabsRow = new LinearLayout(this);
        content.addView(hscroll(tabsRow));
        listHolder = Ui.vbox(this);
        content.addView(listHolder);
        draw();

        int bid = getIntent().getIntExtra("booking_id", -1);
        if (getIntent().getBooleanExtra("from_booking", false) && bid > 0) {
            showSubmitted(db.getBooking(bid));
        }
    }

    private void showSubmitted(Models.Booking nb) {
        if (nb == null) return;
        String pay = "Unpaid".equals(nb.payStatus)
                ? "Please pay before " + new SimpleDateFormat("HH:mm, d MMM", Util.EN).format(new Date(nb.payDeadline)) + "."
                : "Waiting Verification".equals(nb.payStatus)
                  ? "Your payment is waiting for admin verification."
                  : "Waiting for admin confirmation.";
        new AlertDialog.Builder(this)
                .setTitle("Booking Submitted")
                .setMessage(nb.doctorName + "\n" + Util.fmtDate(nb.date) + " • " + nb.time + "\n" + nb.rs + "\nPatient: " + nb.patient
                        + "\nPayment: " + nb.payment + "\nFee: " + Util.rupiah(nb.fee) + "\n\n" + pay)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        draw();
    }

    private void draw() {
        List<Models.Booking> all = db.getBookings(uid);
        tabsRow.removeAllViews();
        for (final String t : new String[]{"All", "Pending", "Confirmed", "Cancelled"}) {
            int n = 0;
            for (Models.Booking bk : all) {
                if (match(bk, t)) n++;
            }
            TextView c = Ui.chip(this, t + " (" + n + ")", t.equals(tab));
            c.setOnClickListener(v -> {
                tab = t;
                draw();
            });
            tabsRow.addView(c);
        }

        listHolder.removeAllViews();
        int shown = 0;
        for (final Models.Booking bk : all) {
            if (!match(bk, tab)) continue;
            shown++;

            LinearLayout c = Ui.card(this);
            LinearLayout r = Ui.row(this);
            r.addView(DoctorAvatar.view(this, bk.doctorGender, 56));

            LinearLayout col = Ui.vbox(this);
            col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 0, 8, 0));
            col.addView(Ui.tv(this, bk.doctorName, 15, Ui.TX, true));
            col.addView(Ui.tv(this, bk.spec, 12, Ui.SEC, false));
            r.addView(col);
            r.addView(Ui.tag(this, bk.status, statusKind(bk.status)));
            c.addView(r);

            LinearLayout info = Ui.vbox(this);
            info.setBackground(Ui.rect(this, Ui.CHIP, 16));
            info.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            info.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
            info.addView(Ui.tv(this, Util.fmtDate(bk.date) + " • " + bk.time, 13, Ui.TX, true));
            info.addView(Ui.tv(this, bk.rs + " • " + bk.visit, 12, Ui.TX, false));
            info.addView(Ui.tv(this, "Symptoms: " + (bk.symptoms.isEmpty() ? "-" : bk.symptoms) + " • pain " + bk.pain + "/10 • " + bk.payment, 12, Ui.SEC, false));
            if (!bk.payStatus.isEmpty()) {
                info.addView(Ui.tv(this, "Payment status: " + bk.payStatus, 12, Ui.TX, true));
            }
            if ("Unpaid".equals(bk.payStatus) && !bk.payNote.isEmpty()) {
                info.addView(Ui.tv(this, "Payment rejected: " + bk.payNote, 12, Ui.ETX, true));
            }
            info.addView(Ui.tv(this, "Fee: " + Util.rupiah(bk.fee), 12, Ui.SEC, false));
            if ("Unpaid".equals(bk.payStatus) && bk.payDeadline > 0) {
                info.addView(Ui.tv(this, "Pay before " + new SimpleDateFormat("HH:mm, d MMM", Util.EN).format(new Date(bk.payDeadline)) + " or the booking is cancelled", 12, Ui.ETX, false));
            }
            c.addView(info);

            if ("Pending".equals(bk.status) && bk.onlinePay() && "Unpaid".equals(bk.payStatus)) {
                MaterialButton pay = Ui.btn(this, "Pay Now", 0);
                pay.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
                pay.setOnClickListener(v -> {
                    Intent pi = new Intent(this, PaymentActivity.class);
                    pi.putExtra("booking_id", bk.id);
                    startActivity(pi);
                });
                c.addView(pay);
            } else if ("Pending".equals(bk.status) && bk.onlinePay() && "Waiting Verification".equals(bk.payStatus)) {
                MaterialButton wait = Ui.btn(this, "Waiting for admin confirmation", 1);
                wait.setEnabled(false);
                wait.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
                c.addView(wait);
            }

            boolean live = "Pending".equals(bk.status) || "Confirmed".equals(bk.status);
            if (live && !Util.canCancel(bk.date, bk.time) && !Util.isPast(bk.date, bk.time)) {
                TextView lock = Ui.tv(this, "Cancellation is closed less than 2 hours before the visit.", 12, Ui.SEC, false);
                lock.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 10, 0, 0));
                c.addView(lock);
            }
            if (live && Util.canCancel(bk.date, bk.time)) {
                MaterialButton cancel = Ui.btn(this, "Cancel Booking", 2);
                cancel.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
                cancel.setOnClickListener(v -> confirm(
                        "Confirmed".equals(bk.status) && "Paid".equals(bk.payStatus)
                                ? "Cancel this booking? Your payment will need to be refunded by the admin."
                                : "Cancel this booking?",
                        () -> {
                            db.setStatus(bk.id, "Cancelled", false);
                            toast("Booking cancelled");
                            draw();
                        }));
                c.addView(cancel);
            }
            listHolder.addView(c);
        }

        if (shown == 0) {
            TextView hint = Ui.tv(this, "No bookings yet.", 14, Ui.TX, false);
            hint.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 6, 0, 0));
            listHolder.addView(hint);
            listHolder.addView(emptyState("No booking history", "Your appointment bookings will appear here."));
        }
    }
}