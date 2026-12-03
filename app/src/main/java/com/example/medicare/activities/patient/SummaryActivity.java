package com.example.medicare.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.database.Models;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.PayReceiver;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

public class SummaryActivity extends BaseActivity {

    public static LinearLayout doctorCard(BaseActivity a, Models.Doctor d, String tagText, int tagKind) {
        LinearLayout c = Ui.card(a);
        LinearLayout r = Ui.row(a);
        r.addView(DoctorAvatar.view(a, d.gender, 64));

        LinearLayout col = Ui.vbox(a);
        col.setLayoutParams(Ui.wlp(a, Ui.WRAP, 14, 0, 0, 0));
        TextView tag = Ui.tag(a, "●  " + tagText, tagKind);
        tag.setTextSize(12);
        col.addView(tag);

        TextView nm = Ui.tv(a, d.name, 16, Ui.TX, true);
        nm.setLayoutParams(Ui.lp(a, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
        col.addView(nm);
        col.addView(Ui.tv(a, d.spec, 13, Ui.SEC, false));
        r.addView(col);
        c.addView(r);
        return c;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        final Intent in = getIntent();
        final Models.Doctor d = db.getDoctor(in.getIntExtra("doctor_id", -1));
        if (d == null) {
            finish();
            return;
        }
        final String date = in.getStringExtra("date");
        final String time = in.getStringExtra("time");
        final String patient = in.getStringExtra("patient");
        final String visit = in.getStringExtra("visit");
        final String sym = in.getStringExtra("symptoms");
        final String pay = in.getStringExtra("payment");
        final String payPhone = in.getStringExtra("pay_phone") == null ? "" : in.getStringExtra("pay_phone");
        final boolean online = pay != null && (pay.startsWith("General (E-Wallet") || pay.startsWith("General (Virtual Account"));
        final int pain = in.getIntExtra("pain", 0);
        page("MediCare", null, Void.class, -1);

        content.addView(doctorCard(this, d, "Verified", 1));

        LinearLayout c2 = Ui.card(this);
        TextView t2 = Ui.tv(this, "Visit Information", 19, Ui.TX, true);
        t2.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 6));
        c2.addView(t2);
        c2.addView(infoLine(R.drawable.ic_event, Util.fmtDate(date) + " • " + time.replace(" - ", " – ")));
        c2.addView(infoLine(R.drawable.ic_pin, d.rs));
        c2.addView(infoLine(R.drawable.ic_person, "Patient: " + patient));
        c2.addView(infoLine(R.drawable.ic_wallet, "Payment: " + pay));
        if (!payPhone.isEmpty()) c2.addView(infoLine(R.drawable.ic_phone, "Phone: " + payPhone));
        c2.addView(infoLine(R.drawable.ic_list, "Type: " + visit));
        c2.addView(infoLine(R.drawable.ic_medical, "Symptoms: " + (sym.isEmpty() ? "-" : sym)));
        c2.addView(infoLine(R.drawable.ic_clock, "Pain level: " + pain + "/10 (" + Util.painLabel(pain) + ")"));
        content.addView(c2);

        LinearLayout c3 = Ui.card(this);
        LinearLayout fr = Ui.row(this);
        fr.addView(Ui.tv(this, "Estimated Fee", 16, Ui.TX, true));
        fr.addView(Ui.space(this));
        fr.addView(Ui.tv(this, Util.rupiah(d.fee), 19, 0xFF2F6FDB, true));
        c3.addView(fr);
        c3.addView(Ui.tv(this, online
                ? "Next you will get a QR / Virtual Account to pay. The admin will verify your payment."
                : "Paid cashless at the hospital cashier.", 12, Ui.SEC, false));
        content.addView(c3);

        MaterialButton ok = Ui.btn(this, "Confirm Booking", 0);
        MaterialButton ubah = Ui.btn(this, "Modify Data", 1);
        ok.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 14, 0, 4));
        ubah.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 8));
        content.addView(ok);
        content.addView(ubah);

        ok.setOnClickListener(v -> {
            int res = db.addBooking(uid, d.id, date, time, patient, visit, sym, pain, pay, payPhone);
            if (res == 0) {
                Intent i = new Intent(this, online ? PaymentActivity.class : SuccessActivity.class);
                i.putExtra("booking_id", (int) db.lastBookingId);
                if (online) {
                    Models.Booking nb = db.getBooking((int) db.lastBookingId);
                    if (nb != null) PayReceiver.schedule(this, nb.id, nb.payDeadline);
                }
                i.putExtra("pay_status", online ? "Unpaid" : "");
                if (online) i.putExtras(in);

                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            } else {
                toast(res == 1 ? "Failed: this date & time has already been booked by another patient"
                        : res == 2 ? "Failed: session time has passed" : "Doctor is on leave or quota is full");
                finish();
            }
        });
        ubah.setOnClickListener(v -> finish());
    }
}