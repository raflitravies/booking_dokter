package com.example.medicare.activities.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.activities.admin.AdminDashActivity;
import com.example.medicare.activities.patient.HomeActivity;
import com.example.medicare.database.DatabaseHelper;
import com.example.medicare.ui.BgDrawable;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;

public class LoginActivity extends BaseActivity {
    private static final int NAVY = 0xFF0F2A6B;
    private static final int BLUE = 0xFF2F6FDB;
    private static final int BORDER = 0xFFD5E3F7;

    // =========================================================================
    // Shared Auth UI Builders
    // =========================================================================
    public static EditText pillInput(Context c, String hint, int type, int icon) {
        EditText e = Ui.input(c, hint, type);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(Ui.dp(c, 28));
        g.setColor(Color.WHITE);
        g.setStroke(Ui.dp(c, 1), BORDER);
        e.setBackground(g);
        e.setTextColor(NAVY);
        e.setHintTextColor(0xFF7C8DB5);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setPadding(Ui.dp(c, 18), 0, Ui.dp(c, 18), 0);
        e.setCompoundDrawablePadding(Ui.dp(c, 12));
        if (icon != 0) Ui.drawStart(e, icon, BLUE);
        e.setLayoutParams(Ui.lp(c, Ui.MATCH, 54, 0, 7, 0, 7));
        return e;
    }

    public static LinearLayout pillPasswordBox(Context c, EditText etPass) {
        LinearLayout box = Ui.row(c);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(Ui.dp(c, 28));
        g.setColor(Color.WHITE);
        g.setStroke(Ui.dp(c, 1), BORDER);
        box.setBackground(g);
        box.setPadding(0, 0, Ui.dp(c, 14), 0);
        box.setLayoutParams(Ui.lp(c, Ui.MATCH, 54, 0, 7, 0, 7));

        etPass.setBackground(null);
        etPass.setTransformationMethod(PasswordTransformationMethod.getInstance());
        etPass.setLayoutParams(Ui.wlp(c, Ui.MATCH, 0, 0, 0, 0));

        ImageView eye = new ImageView(c);
        eye.setImageResource(android.R.drawable.ic_menu_view);
        eye.setColorFilter(0xFF7C8DB5);
        eye.setAlpha(0.55f);
        eye.setPadding(Ui.dp(c, 6), Ui.dp(c, 6), Ui.dp(c, 6), Ui.dp(c, 6));
        eye.setLayoutParams(Ui.lp(c, 34, 34, 4, 0, 0, 0));

        final boolean[] shown = {false};
        eye.setOnClickListener(v -> {
            shown[0] = !shown[0];
            if (shown[0]) {
                etPass.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                eye.setColorFilter(BLUE);
                eye.setAlpha(1.0f);
            } else {
                etPass.setTransformationMethod(PasswordTransformationMethod.getInstance());
                eye.setColorFilter(0xFF7C8DB5);
                eye.setAlpha(0.55f);
            }
            etPass.setSelection(etPass.getText().length());
        });

        box.addView(etPass);
        box.addView(eye);
        return box;
    }

    public static TextView pillButton(Context c, String text, boolean filled) {
        TextView t = Ui.tv(c, text, 16, filled ? Color.WHITE : BLUE, true);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                filled ? new int[]{0xFF4A86E0, 0xFF5B97EB} : new int[]{Color.WHITE, Color.WHITE}
        );
        g.setCornerRadius(Ui.dp(c, 28));
        if (!filled) g.setStroke(Ui.dp(c, 1), BORDER);
        t.setBackground(g);
        t.setElevation(Ui.dp(c, filled ? 4 : 2));
        t.setClickable(true);
        t.setFocusable(true);
        t.setLayoutParams(Ui.lp(c, Ui.MATCH, 54, 0, 7, 0, 7));
        return t;
    }

    // =========================================================================
    // Lifecycle & Screen Setup
    // =========================================================================
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences("session", Context.MODE_PRIVATE);
        if (sp.getInt("id", -1) != -1) {
            startActivity(new Intent(this, "admin".equals(sp.getString("role", "")) ? AdminDashActivity.class : HomeActivity.class));
            finish();
            return;
        }
        db = new DatabaseHelper(this);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackground(new BgDrawable());

        LinearLayout root = Ui.vbox(this);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(Ui.dp(this, 28), Ui.dp(this, 64), Ui.dp(this, 28), Ui.dp(this, 24));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_medicare);
        logo.setLayoutParams(Ui.lp(this, 112, 112, 0, 0, 0, 8));
        root.addView(logo);

        TextView t = Ui.tv(this, "MediCare", 32, NAVY, true);
        t.setGravity(Gravity.CENTER);
        root.addView(t);

        TextView sub = Ui.tv(this, "Trusted healthcare service in your hands", 13, NAVY, false);
        sub.setGravity(Gravity.CENTER);
        sub.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 6, 0, 44));
        root.addView(sub);

        final EditText etEmail = pillInput(this, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, R.drawable.ic_mail);
        final EditText etPass = pillInput(this, "Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, R.drawable.ic_lock);
        root.addView(etEmail);
        root.addView(pillPasswordBox(this, etPass));

        TextView btnLogin = pillButton(this, "Sign In", true);
        ((LinearLayout.LayoutParams) btnLogin.getLayoutParams()).topMargin = Ui.dp(this, 22);
        TextView btnReg = pillButton(this, "Create Account", false);
        root.addView(btnLogin);
        root.addView(btnReg);

        SpannableString fs = new SpannableString("Forgot password? Contact us");
        fs.setSpan(new ForegroundColorSpan(BLUE), fs.length() - 10, fs.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView forgot = Ui.tv(this, "", 13, NAVY, false);
        forgot.setText(fs);
        forgot.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 22, 0, 6));
        root.addView(forgot);

        TextView tvVersion = Ui.tv(this, "Version 1.0.0", 12, 0xFF5D70A0, false);
        tvVersion.setGravity(Gravity.CENTER);
        root.addView(tvVersion);

        sv.addView(root);
        setContentView(sv);

        btnLogin.setOnClickListener(v -> {
            String e = etEmail.getText().toString().trim();
            String p = etPass.getText().toString();
            if (e.isEmpty() || p.isEmpty()) {
                toast("Email & password are required");
                return;
            }
            String[] u = db.login(e, p);
            if (u == null) {
                toast("Incorrect email or password");
                return;
            }
            getSharedPreferences("session", Context.MODE_PRIVATE).edit()
                    .putInt("id", Integer.parseInt(u[0]))
                    .putString("name", u[1])
                    .putString("role", u[2])
                    .apply();

            Intent i = new Intent(this, "admin".equals(u[2]) ? AdminDashActivity.class : HomeActivity.class);
            i.putExtra("login", true);
            startActivity(i);
            finish();
        });

        btnReg.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        forgot.setOnClickListener(v -> toast("Contact to +62 8672 645 7823 "));
    }
}