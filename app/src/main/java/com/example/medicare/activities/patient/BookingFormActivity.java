package com.example.medicare.activities.patient;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.medicare.database.Models;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class BookingFormActivity extends BaseActivity {
    private Models.Doctor d;
    private String date;
    private String slot;
    private LinearLayout stripHolder;
    private LinearLayout slotsHolder;
    private LinearLayout insuranceLayout;
    private Spinner spJam;
    private Spinner spPay;
    private Spinner spSubPay;
    private Spinner spProv;
    private LinearLayout subExtra;
    private EditText etPayPhone;
    private EditText etName;
    private EditText etOtherSymptoms;
    private EditText etInsNumber;
    private EditText etInsHolder;
    private RadioButton rbTele;
    private final List<CheckBox> cbs = new ArrayList<>();
    private final List<String> jamItems = new ArrayList<>();
    private TextView tvPain;
    private SeekBar sb;

    private TextView label(String s) {
        TextView t = Ui.tv(this, s, 13, Ui.TX, true);
        t.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 4, 14, 0, 2));
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        d = db.getDoctor(getIntent().getIntExtra("doctor_id", -1));
        if (d == null) {
            finish();
            return;
        }
        date = getIntent().getStringExtra("date");
        if (date == null || date.compareTo(Util.today()) < 0) date = Util.today();
        slot = getIntent().getStringExtra("slot");
        if (slot == null) slot = "";
        page("MediCare", null, Void.class, -1);

        LinearLayout hero = Ui.row(this);
        hero.setBackground(Ui.gradient(this, 0xFF4F86DB, 0xFF86B6F2, 24));
        hero.setElevation(Ui.dp(this, 3));
        hero.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        hero.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 8));
        hero.addView(DoctorAvatar.view(this, d.gender, 60));

        LinearLayout hc = Ui.vbox(this);
        hc.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 0, 0, 0));
        hc.addView(Ui.tv(this, d.name, 16, 0xFFFFFFFF, true));
        hc.addView(Ui.tv(this, d.spec, 13, 0xFFEAF3FF, false));
        hc.addView(Ui.tv(this, "★ " + d.rating + " • " + d.rs, 12, 0xFFEAF3FF, false));
        hero.addView(hc);
        content.addView(hero);

        LinearLayout c1 = Ui.card(this);
        c1.addView(Ui.tv(this, "Select Date", 17, Ui.TX, true));
        stripHolder = Ui.vbox(this);
        c1.addView(stripHolder);
        content.addView(c1);

        LinearLayout c2 = Ui.card(this);
        c2.addView(Ui.tv(this, "Visit Session Options", 17, Ui.TX, true));
        slotsHolder = Ui.vbox(this);
        c2.addView(slotsHolder);
        content.addView(c2);

        LinearLayout f = Ui.card(this);
        f.addView(Ui.tv(this, "Patient & Consultation Data", 17, Ui.TX, true));

        f.addView(label("Selected Practice Type"));
        spJam = new Spinner(this);
        Ui.styleSpinner(this, spJam);
        spJam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                String s = pos == 0 || pos >= jamItems.size() ? "" : jamItems.get(pos);
                if (!s.equals(slot)) {
                    slot = s;
                    drawSlots();
                }
            }

            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
        f.addView(spJam);

        f.addView(label("Patient Name"));
        etName = Ui.input(this, "e.g., John Doe", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        etName.setText(uname);
        f.addView(etName);

        f.addView(label("Visit Type"));
        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton rbTatap = new RadioButton(this);
        rbTatap.setText("In-Person");
        rbTatap.setId(View.generateViewId());
        rbTatap.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
        rbTatap.setTextColor(Ui.TX);

        rbTele = new RadioButton(this);
        rbTele.setText("Telemedicine");
        rbTele.setId(View.generateViewId());
        rbTele.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
        rbTele.setTextColor(Ui.TX);

        rg.addView(rbTatap);
        rg.addView(rbTele);
        rbTatap.setChecked(true);
        f.addView(rg);

        f.addView(label("Symptoms Experienced"));
        LinearLayout g1 = new LinearLayout(this);
        for (String g : new String[]{"Fever", "Cough", "Dizziness", "Shortness of Breath"}) {
            CheckBox cb = new CheckBox(this);
            cb.setText(g);
            cb.setTextSize(12);
            cb.setTextColor(Ui.TX);
            cb.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
            cbs.add(cb);
            g1.addView(cb);
        }
        f.addView(hscroll(g1));

        f.addView(label("Other Symptoms (Optional)"));
        etOtherSymptoms = Ui.input(this, "Write other symptoms...", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        f.addView(etOtherSymptoms);

        LinearLayout pr = Ui.row(this);
        pr.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
        TextView pl = Ui.tv(this, "Current Pain Level", 13, Ui.TX, true);
        pl.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        pr.addView(pl);
        tvPain = Ui.tv(this, "", 13, Ui.PD, true);
        pr.addView(tvPain);
        f.addView(pr);

        sb = new SeekBar(this);
        sb.setMax(10);
        sb.setProgress(5);
        sb.setProgressTintList(ColorStateList.valueOf(0xFF4F86DB));
        sb.setThumbTintList(ColorStateList.valueOf(0xFF2F6FDB));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                tvPain.setText(p + " / 10 (" + Util.painLabel(p) + ")");
            }

            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        tvPain.setText("5 / 10 (" + Util.painLabel(5) + ")");
        f.addView(sb);

        LinearLayout pe = Ui.row(this);
        pe.addView(Ui.tv(this, "0 (Minimal)", 11, Ui.SEC, false));
        pe.addView(Ui.space(this));
        pe.addView(Ui.tv(this, "10 (Severe)", 11, Ui.SEC, false));
        f.addView(pe);

        f.addView(label("Health Insurance"));
        spPay = new Spinner(this);
        spPay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"General", "BPJS", "Insurance"}));
        Ui.styleSpinner(this, spPay);
        insuranceLayout = Ui.vbox(this);
        f.addView(spPay);
        f.addView(insuranceLayout);
        spPay.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                updateInsuranceForm(pos);
            }

            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
        updateInsuranceForm(0);
        content.addView(f);

        MaterialButton next = Ui.btn(this, "Proceed to Summary →", 0);
        next.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 10, 0, 8));
        next.setOnClickListener(v -> next());
        content.addView(next);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (d != null && stripHolder != null) {
            drawStrip();
            drawSlots();
        }
    }

    private void drawStrip() {
        stripHolder.removeAllViews();
        stripHolder.addView(strip(date, d.id, iso -> {
            date = iso;
            drawStrip();
            drawSlots();
        }));
    }

    private void drawSlots() {
        if (!slot.isEmpty() && (!d.slots.contains(slot) || db.unavailable(d.id, date, slot))) slot = "";
        slotsHolder.removeAllViews();
        jamItems.clear();
        jamItems.add("-- select session --");

        for (final String s : d.slots) {
            boolean na = db.unavailable(d.id, date, s);
            boolean on = s.equals(slot);
            if (!na) jamItems.add(s);

            LinearLayout c = Ui.vbox(this);
            c.setBackground(on ? Ui.stroke(this, Ui.WHITE, 0xFF4F86DB, 18) : Ui.rect(this, Ui.CHIP, 18));
            c.setPadding(Ui.dp(this, 18), Ui.dp(this, 14), Ui.dp(this, 18), Ui.dp(this, 14));
            c.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 6));
            c.addView(Ui.tv(this, s + " WIB", 15, Ui.TX, true));
            String sub = na ? (Util.isPast(date, s) ? "Time has passed" : "Already booked by another patient") : d.rs;
            c.addView(Ui.tv(this, sub, 12, Ui.SEC, false));

            if (na) c.setAlpha(0.55f);
            else c.setOnClickListener(v -> {
                slot = s;
                drawSlots();
            });
            slotsHolder.addView(c);
        }

        if (d.slots.isEmpty()) {
            slotsHolder.addView(Ui.tv(this, "No practice sessions available.", 12, Ui.SEC, false));
        }
        spJam.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, jamItems));
        int idx = jamItems.indexOf(slot);
        spJam.setSelection(idx < 0 ? 0 : idx);
    }

    private void updateInsuranceForm(int type) {
        insuranceLayout.removeAllViews();
        if (type == 0) {
            insuranceLayout.addView(label("Payment Method (General)"));
            spSubPay = new Spinner(this);
            spSubPay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"E-Wallet", "Virtual Account", "Debit", "Cash on Visit"}));
            Ui.styleSpinner(this, spSubPay);
            insuranceLayout.addView(spSubPay);

            subExtra = Ui.vbox(this);
            insuranceLayout.addView(subExtra);
            spSubPay.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                    updateSubExtra(pos);
                }

                @Override public void onNothingSelected(AdapterView<?> p) {}
            });

            insuranceLayout.addView(label("Phone Number (visible to admin)"));
            etPayPhone = Ui.input(this, "e.g. 08123456789", InputType.TYPE_CLASS_PHONE);
            Models.User me = db.getUser(uid);
            if (me != null && me.phone != null) etPayPhone.setText(me.phone);
            insuranceLayout.addView(etPayPhone);

            TextView tvFee = Ui.tv(this, "Consultation Fee: " + Util.rupiah(d.fee), 13, Ui.PD, true);
            tvFee.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            insuranceLayout.addView(tvFee);
            updateSubExtra(0);
        } else {
            String typeName = type == 1 ? "BPJS" : "Insurance";
            insuranceLayout.addView(label(typeName + " Card Number"));
            etInsNumber = Ui.input(this, "Enter " + typeName.toLowerCase() + " number", InputType.TYPE_CLASS_TEXT);
            insuranceLayout.addView(etInsNumber);

            insuranceLayout.addView(label("Referring Facility / Insured Name"));
            etInsHolder = Ui.input(this, "Enter facility / insured name", InputType.TYPE_CLASS_TEXT);
            insuranceLayout.addView(etInsHolder);
        }
    }

    private void updateSubExtra(int pos) {
        subExtra.removeAllViews();
        spProv = null;
        if (pos == 0 || pos == 1) {
            subExtra.addView(label(pos == 0 ? "Choose E-Wallet" : "Choose Bank"));
            spProv = new Spinner(this);
            String[] opts = pos == 0
                    ? new String[]{"GoPay", "OVO", "DANA", "ShopeePay"}
                    : new String[]{"BCA", "Mandiri", "BNI", "BRI"};
            spProv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opts));
            Ui.styleSpinner(this, spProv);
            subExtra.addView(spProv);
        }
    }

    private void next() {
        String nm = etName.getText().toString().trim();
        if (slot.isEmpty()) {
            toast("Please select a visit session first");
            return;
        }
        if (nm.isEmpty()) {
            toast("Patient name is required");
            return;
        }
        if (db.unavailable(d.id, date, slot)) {
            boolean ps = Util.isPast(date, slot);
            slot = "";
            drawSlots();
            toast(ps ? "This session time has passed" : "Session was just booked by someone else");
            return;
        }

        StringBuilder sym = new StringBuilder();
        for (CheckBox cb : cbs) {
            if (cb.isChecked()) {
                if (sym.length() > 0) sym.append(", ");
                sym.append(cb.getText());
            }
        }
        String otherSym = etOtherSymptoms.getText().toString().trim();
        if (!otherSym.isEmpty()) {
            if (sym.length() > 0) sym.append(", ");
            sym.append(otherSym);
        }

        String payType = spPay.getSelectedItem().toString();
        String finalPay;
        String payPhone = "";
        if ("General".equals(payType)) {
            String subPay = spSubPay != null ? spSubPay.getSelectedItem().toString() : "E-Wallet";
            if (spProv != null && ("E-Wallet".equals(subPay) || "Virtual Account".equals(subPay))) {
                subPay = subPay + " " + spProv.getSelectedItem().toString();
            }
            String ph = etPayPhone != null ? etPayPhone.getText().toString().replaceAll("[^0-9+]", "") : "";
            if (ph.replace("+", "").length() < 9 || ph.replace("+", "").length() > 15) {
                toast("Enter a valid phone number (9-15 digits)");
                return;
            }
            payPhone = ph;
            finalPay = "General (" + subPay + " - " + Util.rupiah(d.fee) + ")";
        } else {
            String num = etInsNumber != null ? etInsNumber.getText().toString().trim() : "";
            String holder = etInsHolder != null ? etInsHolder.getText().toString().trim() : "";
            if (num.isEmpty()) {
                toast(payType + " card number is required");
                return;
            }
            finalPay = payType + " [No: " + num + (holder.isEmpty() ? "" : ", Info: " + holder) + "]";
        }

        Intent i = new Intent(this, SummaryActivity.class);
        i.putExtra("doctor_id", d.id);
        i.putExtra("date", date);
        i.putExtra("time", slot);
        i.putExtra("patient", nm);
        i.putExtra("visit", rbTele.isChecked() ? "Telemedicine" : "In-Person");
        i.putExtra("symptoms", sym.toString());
        i.putExtra("pain", sb.getProgress());
        i.putExtra("payment", finalPay);
        i.putExtra("pay_phone", payPhone);
        startActivity(i);
    }
}