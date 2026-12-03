package com.example.medicare.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.medicare.R;
import com.example.medicare.activities.admin.DoctorFormActivity;
import com.example.medicare.database.Models;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DoctorListActivity extends BaseActivity {
    public static final String[] POLI = {"All", "Cardiology", "Pediatrics", "Ophthalmology", "Neurology", "General", "Dentistry"};
    private String poli = "All";
    private String q = "";
    private LinearLayout chipsRow;
    private LinearLayout listHolder;
    private LinearLayout headerHolder;
    private TextView tvCount;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        page(admin ? "Manage Doctors" : "Doctor List", Void.class, -1);
        String p = getIntent().getStringExtra("poli");
        if (p != null) poli = p;

        headerHolder = Ui.vbox(this);
        content.addView(headerHolder);

        EditText et = Ui.input(this, "Search doctor name or specialty...", InputType.TYPE_CLASS_TEXT);
        Ui.drawStart(et, R.drawable.ic_search, 0xFF2F6FDB);
        et.setCompoundDrawablePadding(Ui.dp(this, 12));
        et.setLayoutParams(Ui.lp(this, Ui.MATCH, 54, 0, 8, 0, 6));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) {}
            @Override public void afterTextChanged(Editable e) {
                q = e.toString().trim();
                drawList();
            }
        });
        content.addView(et);

        chipsRow = new LinearLayout(this);
        content.addView(hscroll(chipsRow));

        LinearLayout th = Ui.row(this);
        tvCount = Ui.tv(this, "", 16, Ui.TX, true);
        th.addView(tvCount);
        th.addView(Ui.space(this));
        if (!admin) th.addView(Ui.tag(this, "● Real-Time Schedule", 1));
        th.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 4));
        content.addView(th);

        listHolder = Ui.vbox(this);
        content.addView(listHolder);

        if (admin) {
            MaterialButton add = Ui.btn(this, "+ Add New Doctor", 0);
            add.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
            add.setOnClickListener(v -> startActivity(new Intent(this, DoctorFormActivity.class)));
            content.addView(add);
        }
        drawHeader();
        drawChips();
        drawList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null && listHolder != null) refresh();
    }

    private void refresh() {
        drawHeader();
        drawList();
    }

    private void drawHeader() {
        headerHolder.removeAllViews();
        if (!admin) return;
        int total = db.countDoctors();
        int act = db.countActiveDoctors();

        LinearLayout hd = Ui.vbox(this);
        hd.setBackground(Ui.gradient(this, 0xFF2457B8, 0xFF4F86DB, 24));
        hd.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        hd.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 4, 0, 10));

        TextView t = Ui.tv(this, "ADMIN PORTAL", 10, 0xFFFFFFFF, true);
        t.setBackground(Ui.rect(this, 0x33FFFFFF, 12));
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 3), Ui.dp(this, 10), Ui.dp(this, 3));
        hd.addView(t);

        TextView h = Ui.tv(this, "Medical Staff Management", 20, 0xFFEAF1FF, true);
        h.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 2));
        hd.addView(h);
        hd.addView(Ui.tv(this, "Manage schedules, specialist profiles, and daily consultation quota allocation.", 12, 0xFFD3E4FE, false));

        LinearLayout kpi = new LinearLayout(this);
        kpi.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
        int[] v = {total, act, total - act};
        String[] l = {"Total Doctors", "Active Practice", "On Leave"};
        int[] col = {0xFFEAF1FF, 0xFF5CDE97, 0xFFB7C6EE};
        for (int i = 0; i < 3; i++) {
            LinearLayout c = Ui.vbox(this);
            c.setGravity(Gravity.CENTER);
            c.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
            c.addView(Ui.tv(this, String.valueOf(v[i]), 18, col[i], true));
            c.addView(Ui.tv(this, l[i], 11, 0xB3D3E4FE, false));
            kpi.addView(c);
        }
        hd.addView(kpi);
        headerHolder.addView(hd);
    }

    private void drawChips() {
        chipsRow.removeAllViews();
        for (final String p : POLI) {
            TextView c = Ui.chip(this, p, p.equals(poli));
            c.setOnClickListener(v -> {
                poli = p;
                drawChips();
                drawList();
            });
            chipsRow.addView(c);
        }
    }

    private void drawList() {
        listHolder.removeAllViews();
        List<Models.Doctor> list = db.getDoctors(q, poli);
        tvCount.setText(admin ? "Practice List (" + list.size() + " Doctors)" : "Available Doctors (" + list.size() + ")");
        if (list.isEmpty()) {
            listHolder.addView(Ui.tv(this, "Doctor not found.", 13, Ui.SEC, false));
        }
        for (Models.Doctor d : list) {
            listHolder.addView(admin ? adminCard(d) : userCard(d));
        }
    }

    private View userCard(final Models.Doctor d) {
        LinearLayout c = Ui.card(this);
        LinearLayout top = Ui.row(this);
        top.addView(DoctorAvatar.view(this, d.gender, 64));

        LinearLayout col = Ui.vbox(this);
        col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 0, 8, 0));
        col.addView(Ui.tv(this, d.name, 16, Ui.TX, true));
        col.addView(Ui.tv(this, d.spec, 13, Ui.SEC, false));

        LinearLayout l1 = Ui.row(this);
        l1.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 0));
        l1.addView(Ui.icon(this, R.drawable.ic_star, 15, 0xFFF59E0B));
        l1.addView(Ui.tv(this, " " + d.rating + " (" + d.reviews + " reviews)", 12, Ui.TX, true));
        col.addView(l1);
        top.addView(col);
        c.addView(top);

        LinearLayout pills = Ui.row(this);
        pills.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
        TextView pin = Ui.tv(this, d.rs, 12, 0xFF2F6FDB, true);
        pin.setBackground(Ui.rect(this, Ui.CHIP, 16));
        pin.setPadding(Ui.dp(this, 10), Ui.dp(this, 5), Ui.dp(this, 12), Ui.dp(this, 5));
        Ui.drawStart(pin, R.drawable.ic_pin, 0xFF2F6FDB);
        pills.addView(pin);
        c.addView(pills);

        LinearLayout l2 = Ui.row(this);
        l2.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 0));
        l2.addView(Ui.icon(this, R.drawable.ic_clock, 15, 0xFF2F6FDB));
        l2.addView(Ui.tv(this, "  " + (d.slots.isEmpty() ? "-" : d.slots.get(0)) + "  ·  " + d.exp + " yrs", 12, Ui.SEC, false));
        c.addView(l2);

        LinearLayout bot = Ui.row(this);
        bot.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
        LinearLayout fee = Ui.vbox(this);
        fee.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        fee.addView(Ui.tv(this, "Consultation Fee", 12, Ui.SEC, false));
        fee.addView(Ui.tv(this, Util.rupiah(d.fee), 18, Ui.TX, true));
        bot.addView(fee);

        MaterialButton btn = Ui.btn(this, !d.active ? "On Leave" : d.full() ? "Full Quota" : "Book Appointment", 0);
        btn.setLayoutParams(Ui.lp(this, 150, Ui.WRAP, 0, 0, 0, 0));
        if (!d.active || d.full()) Ui.disable(btn);
        else btn.setOnClickListener(v -> openBooking(d.id, Util.today(), ""));
        bot.addView(btn);
        c.addView(bot);
        return c;
    }

    private View adminCard(final Models.Doctor d) {
        LinearLayout c = Ui.card(this);
        LinearLayout top = Ui.row(this);
        top.addView(DoctorAvatar.view(this, d.gender, 60));

        LinearLayout col = Ui.vbox(this);
        col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 12, 0, 0, 0));

        LinearLayout nr = Ui.row(this);
        TextView nm = Ui.tv(this, d.name, 14, Ui.TX, true);
        nm.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 6, 0));
        nr.addView(nm);
        nr.addView(Ui.tag(this, d.active ? "Active" : "On Leave", d.active ? 1 : 0));
        col.addView(nr);
        col.addView(Ui.tv(this, d.spec, 12, Ui.SEC, false));

        LinearLayout q2 = Ui.row(this);
        q2.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 0));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(d.quotaMax);
        pb.setProgress(d.quotaUsed);
        pb.setLayoutParams(Ui.wlp(this, 6, 0, 0, 8, 0));
        q2.addView(pb);
        q2.addView(Ui.tv(this, "Quota " + d.quotaUsed + "/" + d.quotaMax, 11, Ui.SEC, false));
        col.addView(q2);
        top.addView(col);
        c.addView(top);

        LinearLayout acts = Ui.row(this);
        acts.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
        MaterialButton bj = Ui.btn(this, "Schedule", 1);
        MaterialButton be = Ui.btn(this, "Edit", 1);
        MaterialButton bd = Ui.btn(this, "Delete", 2);
        bj.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 6, 0));
        be.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 6, 0));
        bd.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 0));

        bj.setOnClickListener(v -> scheduleDialog(d));
        be.setOnClickListener(v -> {
            Intent i = new Intent(this, DoctorFormActivity.class);
            i.putExtra("doctor_id", d.id);
            startActivity(i);
        });
        bd.setOnClickListener(v -> confirm("Are you sure you want to delete " + d.name + "?", () -> {
            db.deleteDoctor(d.id);
            toast("Doctor deleted");
            refresh();
        }));

        acts.addView(bj);
        acts.addView(be);
        acts.addView(bd);
        c.addView(acts);
        return c;
    }

    private AlertDialog.Builder dialog(String title, View body) {
        ScrollView sv = new ScrollView(this);
        LinearLayout box = Ui.vbox(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        box.addView(body);
        sv.addView(box);
        return new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(sv)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null);
    }

    private void scheduleDialog(final Models.Doctor d) {
        LinearLayout f = Ui.vbox(this);
        final Spinner st = new Spinner(this);
        st.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Active Practice", "On Leave"}));
        Ui.styleSpinner(this, st);
        st.setSelection(d.active ? 0 : 1);

        final EditText sl = Ui.input(this, "Sessions, separated by commas", InputType.TYPE_CLASS_TEXT);
        sl.setText(TextUtils.join(", ", d.slots));

        f.addView(Ui.tv(this, "Status", 13, Ui.TX, true));
        f.addView(st);
        f.addView(Ui.tv(this, "Practice sessions (e.g., 09:00 - 12:00, 13:00 - 15:00)", 13, Ui.TX, true));
        f.addView(sl);

        final AlertDialog dlg = dialog("Schedule " + d.name, f).create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            for (String s : sl.getText().toString().split(",")) {
                if (s.trim().isEmpty()) continue;
                if (sb.length() > 0) sb.append(",");
                sb.append(s.trim());
            }
            if (sb.length() == 0) {
                toast("At least 1 session");
                return;
            }
            db.setSchedule(d.id, st.getSelectedItemPosition() == 0, sb.toString());
            dlg.dismiss();
            toast("Schedule updated");
            refresh();
        });
    }
}