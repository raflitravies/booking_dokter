package com.example.medicare.activities.patient;

import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.database.Models;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends BaseActivity {
    private static final int BLUE = 0xFF2F6FDB;

    private LinearLayout field(int icon, String label, EditText e) {
        LinearLayout r = Ui.row(this);
        r.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 0, 0, 0));
        r.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        r.addView(Ui.icon(this, icon, 24, BLUE));

        LinearLayout col = Ui.vbox(this);
        col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 16, 0, 0, 0));
        col.addView(Ui.tv(this, label, 12, Ui.TX, true));
        e.setBackground(null);
        e.setPadding(0, 0, 0, 0);
        e.setTextSize(14);
        e.setLayoutParams(Ui.lp(this, Ui.MATCH, 34, 0, 0, 0, 0));
        col.addView(e);
        r.addView(col);
        return r;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(Ui.CARD_LINE);
        v.setLayoutParams(Ui.lp(this, Ui.MATCH, 1, 0, 2, 0, 2));
        return v;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        page("MediCare", "My Profile", Void.class, 2);

        Models.User user = db.getUser(uid);

        final EditText etName = Ui.input(this, "Name / Username", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        final EditText etEmail = Ui.input(this, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        final EditText etPhone = Ui.input(this, "Phone Number", InputType.TYPE_CLASS_PHONE);
        final EditText etPass = Ui.input(this, "New Password (leave blank if unchanged)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        if (user != null) {
            etName.setText(user.name);
            etEmail.setText(user.email);
            etPhone.setText(user.phone != null ? user.phone : "");
        }

        if (admin) {
            TextView sec = Ui.tv(this, "Account Information", 18, Ui.TX, true);
            sec.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 10, 0, 6));
            content.addView(sec);
            String[] lb = {"Name / Username", "Email", "New Password"};
            EditText[] ed = {etName, etEmail, etPass};
            for (int i = 0; i < 3; i++) {
                TextView l = Ui.tv(this, lb[i], 14, Ui.TX, true);
                l.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 6, 10, 0, 2));
                content.addView(l);
                content.addView(ed[i]);
            }
        } else {
            LinearLayout head = Ui.vbox(this);
            head.setGravity(Gravity.CENTER_HORIZONTAL);
            head.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 4, 0, 8));
            boolean fem = user != null && "Female".equals(user.gender);
            ImageView av = Ui.avatar(this, uname, fem, 110);
            head.addView(av);
            TextView nm = Ui.tv(this, user != null ? user.name : uname, 18, Ui.TX, true);
            nm.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            head.addView(nm);
            content.addView(head);

            LinearLayout card = Ui.card(this);
            TextView sec = Ui.tv(this, "Account Information", 19, Ui.TX, true);
            sec.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 6));
            card.addView(sec);
            card.addView(field(R.drawable.ic_person, "Name / Username", etName));
            card.addView(divider());
            card.addView(field(R.drawable.ic_mail, "Email", etEmail));
            card.addView(divider());
            card.addView(field(R.drawable.ic_phone, "Phone Number", etPhone));
            card.addView(divider());
            card.addView(field(R.drawable.ic_lock, "New Password", etPass));
            content.addView(card);
        }

        MaterialButton btnSave = Ui.btn(this, "Save Changes", 0);
        btnSave.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 22, 0, 8));
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = admin ? (user != null && user.phone != null ? user.phone : "") : etPhone.getText().toString().trim();
            String pass = etPass.getText().toString();

            if (name.isEmpty() || email.isEmpty()) {
                toast("Name and email are required");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Invalid email format");
                return;
            }
            if (!pass.trim().isEmpty() && pass.length() < 6) {
                toast("Password must be at least 6 characters");
                return;
            }

            boolean ok = db.updateUser(uid, name, email, phone, pass);
            if (ok) {
                getSharedPreferences("session", Context.MODE_PRIVATE).edit()
                        .putString("name", name).apply();
                etPass.setText("");
                toast("Profile updated successfully");
            } else {
                toast("Failed to update profile (email may already be in use)");
            }
        });
        content.addView(btnSave);

        MaterialButton btnLogout = Ui.btn(this, "Sign Out (Logout)", 2);
        btnLogout.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 4, 0, 8));
        btnLogout.setOnClickListener(v -> confirm("Sign out of account?", () -> logout()));
        content.addView(btnLogout);
    }
}