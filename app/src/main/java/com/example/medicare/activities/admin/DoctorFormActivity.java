package com.example.medicare.activities.admin;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.example.medicare.R;
import com.example.medicare.activities.patient.DoctorListActivity;
import com.example.medicare.database.Models;
import com.example.medicare.ui.GenderPicker;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class DoctorFormActivity extends BaseActivity {
    private static final int BLUE = 0xFF2F6FDB;

    private LinearLayout pillRow(int icon, View input) {
        LinearLayout r = Ui.row(this);
        r.setBackground(Ui.stroke(this, Ui.WHITE, Ui.OL, 30));
        r.setPadding(Ui.dp(this, 7), 0, Ui.dp(this, 12), 0);
        r.setLayoutParams(Ui.lp(this, Ui.MATCH, 58, 0, 6, 0, 6));
        r.addView(Ui.iconCircle(this, icon, 42, Ui.CHIP, BLUE));
        input.setLayoutParams(Ui.wlp(this, Ui.MATCH, 12, 0, 0, 0));
        r.addView(input);
        return r;
    }

    private EditText plain(String hint, int type) {
        EditText e = Ui.input(this, hint, type);
        e.setBackground(null);
        e.setPadding(0, 0, 0, 0);
        e.setTextSize(15);
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        if (!admin) {
            finish();
            return;
        }
        final Models.Doctor d = db.getDoctor(getIntent().getIntExtra("doctor_id", 0));
        page("MediCare", null, Void.class, -1);

        LinearLayout card = Ui.card(this);
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 18), Ui.dp(this, 14), Ui.dp(this, 18));
        card.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 6));

        LinearLayout head = Ui.row(this);
        head.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 4, 0, 0, 10));
        View bar = new View(this);
        bar.setBackground(Ui.rect(this, 0xFF2F6FDB, 3));
        bar.setLayoutParams(Ui.lp(this, 4, 22, 0, 0, 10, 0));
        head.addView(bar);
        head.addView(Ui.tv(this, d == null ? "Add Doctor" : "Edit Doctor", 20, Ui.TX, true));
        card.addView(head);

        final EditText n = plain("Doctor Name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        final EditText s = plain("Specialization", InputType.TYPE_CLASS_TEXT);
        final EditText rs = plain("Hospital / Clinic", InputType.TYPE_CLASS_TEXT);
        final EditText fee = plain("Consultation Fee", InputType.TYPE_CLASS_NUMBER);
        final EditText qt = plain("Daily Quota", InputType.TYPE_CLASS_NUMBER);

        final Spinner sp = new Spinner(this);
        final List<String> pl = Arrays.asList(DoctorListActivity.POLI).subList(1, DoctorListActivity.POLI.length);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, pl));
        sp.setBackground(null);

        final GenderPicker gp = new GenderPicker(this);
        gp.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 8));

        if (d != null) {
            n.setText(d.name);
            s.setText(d.spec);
            rs.setText(d.rs);
            fee.setText(String.valueOf(d.fee));
            qt.setText(String.valueOf(d.quotaMax));
            sp.setSelection(Math.max(0, pl.indexOf(d.poli)));
            gp.set(d.gender);
        } else {
            rs.setText("Mitra Sehat Hospital, Jakarta");
        }

        card.addView(pillRow(R.drawable.ic_person, n));
        card.addView(gp);
        card.addView(pillRow(R.drawable.ic_stethoscope, s));
        card.addView(pillRow(R.drawable.ic_event, sp));
        card.addView(pillRow(R.drawable.ic_pin, rs));
        card.addView(pillRow(R.drawable.ic_star, fee));
        card.addView(pillRow(R.drawable.ic_clock, qt));

        LinearLayout acts = Ui.row(this);
        acts.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
        MaterialButton cancel = Ui.btn(this, "CANCEL", 1);
        MaterialButton save = Ui.btn(this, "SAVE", 0);
        cancel.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 6, 0));
        save.setLayoutParams(Ui.wlp(this, Ui.WRAP, 6, 0, 0, 0));

        cancel.setOnClickListener(v -> finish());
        save.setOnClickListener(v -> {
            String nm = n.getText().toString().trim();
            String sc = s.getText().toString().trim();
            String r = rs.getText().toString().trim();
            int fe = 0;
            int q2 = 0;
            try {
                fe = Integer.parseInt(fee.getText().toString().trim());
                q2 = Integer.parseInt(qt.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            String g = gp.get();
            if (nm.isEmpty() || sc.isEmpty() || r.isEmpty() || fe <= 0 || q2 <= 0) {
                toast("All fields are required");
                return;
            }
            if (g == null) {
                toast("Select doctor's gender");
                return;
            }
            db.saveDoctor(d == null ? 0 : d.id, nm, sc, sp.getSelectedItem().toString(), r, fe, q2, g);
            toast("Doctor data saved");
            finish();
        });

        acts.addView(cancel);
        acts.addView(save);
        card.addView(acts);
        content.addView(card);
    }
}