package com.example.medicare.activities.admin;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.medicare.database.Models;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.PayReceiver;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class InboxActivity extends BaseActivity {
    private String tab = "All";
    private LinearLayout tabsRow;
    private LinearLayout listHolder;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        if (!admin) {
            finish();
            return;
        }
        page("MediCare", "Incoming Bookings", Void.class, 1);
        if (getIntent().getStringExtra("tab") != null) {
            tab = getIntent().getStringExtra("tab");
        }
        tabsRow = new LinearLayout(this);
        content.addView(hscroll(tabsRow));
        listHolder = Ui.vbox(this);
        content.addView(listHolder);
        draw();
    }

    private boolean match(Models.Booking x, String t) {
        if ("All".equals(t)) return true;
        if ("To Verify".equals(t)) return "Pending".equals(x.status) && "Waiting Verification".equals(x.payStatus);
        if ("Refunds".equals(t)) return "Refund Pending".equals(x.payStatus);
        return x.status.equals(t);
    }

    private void draw() {
        tabsRow.removeAllViews();
        List<Models.Booking> counts = db.getBookings(null);
        for (final String t : new String[]{"All", "Pending", "To Verify", "Confirmed", "Rejected", "Cancelled", "Refunds"}) {
            int cnt = 0;
            for (Models.Booking x : counts) {
                if (match(x, t)) cnt++;
            }
            TextView c = Ui.chip(this, t + " (" + cnt + ")", t.equals(tab));
            c.setOnClickListener(v -> {
                tab = t;
                draw();
            });
            tabsRow.addView(c);
        }

        listHolder.removeAllViews();
        List<Models.Booking> all = db.getBookings(null);
        int shown = 0;
        for (final Models.Booking bk : all) {
            if (!match(bk, tab)) continue;
            shown++;

            LinearLayout wrap = Ui.card(this);
            wrap.setOrientation(LinearLayout.HORIZONTAL);
            wrap.setPadding(0, 0, 0, 0);

            View bar = new View(this);
            bar.setBackground(Ui.rect(this, bk.pain >= 8 ? 0xFFDC2626 : Ui.PRI, 3));
            bar.setLayoutParams(Ui.lp(this, 5, Ui.MATCH, 10, 14, 0, 14));
            wrap.addView(bar);

            LinearLayout c = Ui.vbox(this);
            c.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
            c.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));

            LinearLayout r = Ui.row(this);
            r.addView(Ui.avatar(this, bk.patient, "Female".equals(bk.gender), 48));

            LinearLayout col = Ui.vbox(this);
            col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 12, 0, 8, 0));
            col.addView(Ui.tv(this, bk.patient, 14, Ui.TX, true));
            col.addView(Ui.tv(this, bk.gender + (bk.age > 0 ? " · " + bk.age + " yrs" : ""), 12, Ui.SEC, false));
            r.addView(col);
            r.addView(Ui.tag(this, bk.status, statusKind(bk.status)));
            c.addView(r);

            TextView d = Ui.tv(this, bk.doctorName + " (" + bk.spec + ")\n" + Util.fmtDate(bk.date) + " · " + bk.time, 13, Ui.TX, false);
            d.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 4));
            c.addView(d);
            c.addView(Ui.tag(this, "Pain " + bk.pain + "/10 (" + Util.painLabel(bk.pain) + ")", bk.pain >= 8 ? 2 : 3));

            TextView kl = Ui.tv(this, "CHIEF COMPLAINT", 11, Ui.SEC, true);
            kl.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            c.addView(kl);
            c.addView(Ui.tv(this, bk.symptoms.isEmpty() ? "-" : bk.symptoms, 13, Ui.TX, false));

            TextView pl = Ui.tv(this, "PAYMENT", 11, Ui.SEC, true);
            pl.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            c.addView(pl);
            c.addView(Ui.tv(this, bk.payment + (bk.payStatus.isEmpty() ? "" : "\nStatus: " + bk.payStatus), 13, Ui.TX, false));

            TextView ph = Ui.tv(this, "Phone: " + bk.contactPhone(), 13, Ui.TX, true);
            ph.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 4, 0, 0));
            c.addView(ph);

            if (!bk.paySender.isEmpty()) {
                TextView sn = Ui.tv(this, "Sender: " + bk.paySender, 13, Ui.TX, false);
                sn.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 2, 0, 0));
                c.addView(sn);
            }
            if ("Unpaid".equals(bk.payStatus) && bk.payDeadline > 0) {
                TextView dl = Ui.tv(this, "Pay before " + new SimpleDateFormat("HH:mm, d MMM", Util.EN).format(new Date(bk.payDeadline)), 12, Ui.ETX, false);
                dl.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 2, 0, 0));
                c.addView(dl);
            }
            if (!bk.payProof.isEmpty() && new File(bk.payProof).exists()) {
                MaterialButton pv = Ui.btn(this, "View Payment Proof", 4);
                pv.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
                pv.setOnClickListener(v -> {
                    ImageView iv = new ImageView(this);
                    iv.setAdjustViewBounds(true);
                    iv.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
                    iv.setImageBitmap(BitmapFactory.decodeFile(bk.payProof));
                    new AlertDialog.Builder(this)
                            .setTitle("Payment Proof")
                            .setView(iv)
                            .setPositiveButton("Close", null)
                            .show();
                });
                c.addView(pv);
            }
            if ("Refund Pending".equals(bk.payStatus)) {
                MaterialButton rf = Ui.btn(this, "Refund Done", 3);
                rf.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
                rf.setOnClickListener(v -> confirm("Mark refund as done?", () -> {
                    db.refundDone(bk.id);
                    toast("Refund marked as done");
                    draw();
                }));
                c.addView(rf);
            }

            if ("Pending".equals(bk.status) && "Waiting Verification".equals(bk.payStatus)) {
                MaterialButton vp = Ui.btn(this, "Verify Payment", 1);
                vp.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
                vp.setOnClickListener(v -> {
                    db.verifyPayment(bk.id);
                    toast("Payment verified");
                    draw();
                });
                c.addView(vp);

                MaterialButton rp = Ui.btn(this, "Reject Payment", 2);
                rp.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 0));
                rp.setOnClickListener(v -> {
                    AlertDialog.Builder bl = new AlertDialog.Builder(this);
                    bl.setTitle("Reject Payment");
                    bl.setMessage("Reason (e.g. wrong amount, proof unclear). The patient can pay again.");
                    final EditText why = Ui.input(this, "Reason...", InputType.TYPE_CLASS_TEXT);
                    bl.setView(why);
                    bl.setPositiveButton("Reject", (dlg, w) -> {
                        db.rejectPayment(bk.id, why.getText().toString());
                        Models.Booking nb = db.getBooking(bk.id);
                        if (nb != null) PayReceiver.schedule(this, nb.id, nb.payDeadline);
                        toast("Payment rejected, patient notified");
                        draw();
                    });
                    bl.setNegativeButton("Cancel", null);
                    bl.show();
                });
                c.addView(rp);
            }

            if ("Pending".equals(bk.status)) {
                LinearLayout acts = Ui.row(this);
                MaterialButton ok = Ui.btn(this, "Confirm", 3);
                MaterialButton no = Ui.btn(this, "Reject", 2);
                ok.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 8, 6, 0));
                no.setLayoutParams(Ui.wlp(this, Ui.WRAP, 6, 8, 0, 0));

                ok.setOnClickListener(v -> {
                    if (bk.onlinePay() && !"Paid".equals(bk.payStatus)) {
                        toast("Payment not verified yet (" + (bk.payStatus.isEmpty() ? "unpaid" : bk.payStatus) + ")");
                        return;
                    }
                    db.setStatus(bk.id, "Confirmed", true, null);
                    toast("Booking confirmed");
                    draw();
                });

                no.setOnClickListener(v -> {
                    AlertDialog.Builder bld = new AlertDialog.Builder(this);
                    bld.setTitle("Reject Booking");
                    bld.setMessage("Enter rejection reason:");
                    final EditText input = Ui.input(this, "Rejection reason...", InputType.TYPE_CLASS_TEXT);
                    bld.setView(input);
                    bld.setPositiveButton("Reject", (dialog, which) -> {
                        String reason = input.getText().toString().trim();
                        db.setStatus(bk.id, "Rejected", true, reason);
                        toast("Booking rejected");
                        draw();
                    });
                    bld.setNegativeButton("Cancel", null);
                    bld.show();
                });

                acts.addView(ok);
                acts.addView(no);
                c.addView(acts);
            }

            wrap.addView(c);
            listHolder.addView(wrap);
        }

        if (shown == 0) {
            TextView hint = Ui.tv(this, "No incoming bookings.", 14, Ui.TX, false);
            hint.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 6, 0, 0));
            listHolder.addView(hint);
            listHolder.addView(emptyState("No incoming bookings", "Patient bookings will appear here."));
        }
    }
}