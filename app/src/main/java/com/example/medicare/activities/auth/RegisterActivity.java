package com.example.medicare.activities.auth;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.database.DatabaseHelper;
import com.example.medicare.ui.BgDrawable;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.google.android.material.button.MaterialButton;

public class RegisterActivity extends BaseActivity {
    private boolean sync;

    private RadioButton rb(String t) {
        RadioButton r = new RadioButton(this);
        r.setText(t);
        r.setTextColor(Ui.TX);
        r.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
        r.setId(View.generateViewId());
        return r;
    }

    private TextView label(String s) {
        TextView t = Ui.tv(this, s, 13, Ui.TX, true);
        t.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 6, 14, 0, 4));
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);

        ScrollView sv = new ScrollView(this);
        sv.setBackground(new BgDrawable());

        LinearLayout root = Ui.vbox(this);
        root.setPadding(Ui.dp(this, 24), Ui.dp(this, 40), Ui.dp(this, 24), Ui.dp(this, 24));

        TextView title = Ui.tv(this, "Create Account", 26, Ui.TX, true);
        title.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 6, 0, 0, 4));
        root.addView(title);

        TextView sub = Ui.tv(this, "Register to book appointments with your chosen doctor", 13, Ui.SEC, false);
        sub.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 6, 0, 0, 18));
        root.addView(sub);

        final EditText etName = LoginActivity.pillInput(this, "Full Name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME, R.drawable.ic_person);
        final EditText etEmail = LoginActivity.pillInput(this, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, R.drawable.ic_mail);
        final EditText etPass = LoginActivity.pillInput(this, "Password (min 6 characters)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, R.drawable.ic_lock);
        root.addView(etName);
        root.addView(etEmail);
        root.addView(LoginActivity.pillPasswordBox(this, etPass));

        root.addView(label("Gender"));
        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(RadioGroup.HORIZONTAL);
        final RadioButton rbL = rb("Male");
        final RadioButton rbP = rb("Female");
        rg.addView(rbL);
        rg.addView(rbP);
        rbL.setChecked(true);
        root.addView(rg);

        root.addView(label("Blood Type"));
        final Spinner spBlood = new Spinner(this);
        spBlood.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"A", "B", "AB", "O"}));
        Ui.styleSpinner(this, spBlood);
        root.addView(spBlood);

        root.addView(label("Age (type or slide)"));
        LinearLayout ageRow = Ui.row(this);
        final EditText etAge = LoginActivity.pillInput(this, "Age", InputType.TYPE_CLASS_NUMBER, 0);
        etAge.setLayoutParams(Ui.lp(this, 90, 52, 0, 0, 12, 0));
        etAge.setText("25");
        etAge.setGravity(Gravity.CENTER);

        final SeekBar sb = new SeekBar(this);
        sb.setMax(99);
        sb.setProgress(24);
        sb.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        ageRow.addView(etAge);
        ageRow.addView(sb);
        root.addView(ageRow);

        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (!user) return;
                sync = true;
                etAge.setText(String.valueOf(p + 1));
                sync = false;
            }

            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        etAge.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) {}

            @Override
            public void afterTextChanged(Editable e) {
                if (sync) return;
                try {
                    int v = Integer.parseInt(e.toString());
                    if (v >= 1 && v <= 100) sb.setProgress(v - 1);
                } catch (NumberFormatException ignored) {}
            }
        });

        final CheckBox cb = new CheckBox(this);
        cb.setText("I agree to the terms & conditions");
        cb.setTextColor(Ui.TX);
        cb.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
        root.addView(cb);

        MaterialButton btnReg = Ui.btn(this, "Register", 0);
        MaterialButton btnBack = Ui.btn(this, "Back", 4);
        root.addView(btnReg);
        root.addView(btnBack);

        sv.addView(root);
        setContentView(sv);

        btnReg.setOnClickListener(v -> {
            String n = etName.getText().toString().trim();
            String e = etEmail.getText().toString().trim();
            String p = etPass.getText().toString();
            int age = 0;
            try {
                age = Integer.parseInt(etAge.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            if (n.isEmpty() || e.isEmpty() || p.isEmpty()) {
                toast("All fields are required");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                toast("Invalid email format");
                return;
            }
            if (p.length() < 6) {
                toast("Password must be at least 6 characters");
                return;
            }
            if (age < 1 || age > 100) {
                toast("Age must be between 1 and 100 years");
                return;
            }
            if (!cb.isChecked()) {
                toast("Please check the agreement first");
                return;
            }

            boolean ok = db.register(n, e, p, rbP.isChecked() ? "Female" : "Male", spBlood.getSelectedItem().toString(), age);
            if (ok) {
                toast("Registration successful, please sign in");
                finish();
            } else {
                toast("Email is already registered");
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}