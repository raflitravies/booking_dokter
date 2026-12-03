package com.example.medicare.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.medicare.R;
import com.example.medicare.activities.admin.AdminDashActivity;
import com.example.medicare.activities.admin.InboxActivity;
import com.example.medicare.activities.auth.LoginActivity;
import com.example.medicare.activities.patient.BookingFormActivity;
import com.example.medicare.activities.patient.HistoryActivity;
import com.example.medicare.activities.patient.HomeActivity;
import com.example.medicare.activities.patient.NotifActivity;
import com.example.medicare.activities.patient.ProfileActivity;
import com.example.medicare.database.DatabaseHelper;
import com.example.medicare.ui.BgDrawable;
import com.example.medicare.ui.EmptyStateDrawable;

public abstract class BaseActivity extends AppCompatActivity {
    protected DatabaseHelper db;
    protected int uid = -1;
    protected String role = "user";
    protected String uname = "";
    protected boolean admin;
    protected LinearLayout content;
    private TextView badge;

    public interface Pick {
        void on(String iso);
    }

    // =========================================================================
    // Session & Authentication
    // =========================================================================
    protected boolean requireLogin() {
        db = new DatabaseHelper(this);
        db.expireUnpaid();
        SharedPreferences sp = getSharedPreferences("session", Context.MODE_PRIVATE);
        uid = sp.getInt("id", -1);
        uname = sp.getString("name", "");
        role = sp.getString("role", "user");
        admin = "admin".equals(role);
        if (uid == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return false;
        }
        return true;
    }

    protected String target() {
        return admin ? "admin" : String.valueOf(uid);
    }

    protected void logout() {
        getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().apply();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    // =========================================================================
    // Page Scaffold & Bottom Navigation
    // =========================================================================
    protected void page(String heading, final Class<?> back, int nav) {
        page("MediCare", heading, back, nav);
    }

    protected void page(String brand, String heading, final Class<?> back, int nav) {
        setContentView(R.layout.activity_page);
        findViewById(R.id.root).setBackground(new BgDrawable());
        content = findViewById(R.id.content);
        ((TextView) findViewById(R.id.tvTitle)).setText(brand);

        TextView hd = findViewById(R.id.tvHeading);
        if (heading == null) {
            hd.setVisibility(View.GONE);
        } else {
            hd.setText(heading);
            hd.setVisibility(View.VISIBLE);
        }

        ImageView bb = findViewById(R.id.btnBack);
        if (back == null) {
            bb.setVisibility(View.GONE);
        } else {
            bb.setVisibility(View.VISIBLE);
            bb.setImageResource(R.drawable.ic_back);
            bb.setColorFilter(Ui.TX);
            bb.setOnClickListener(v -> {
                if (back != Void.class) startActivity(new Intent(this, back));
                finish();
            });
        }

        ((ImageView) findViewById(R.id.imgBell)).setColorFilter(Ui.TX);
        findViewById(R.id.bellWrap).setOnClickListener(v -> startActivity(new Intent(this, NotifActivity.class)));
        badge = findViewById(R.id.tvBadge);
        buildNav(nav);
    }

    private void buildNav(int nav) {
        LinearLayout bar = findViewById(R.id.navBar);
        if (nav < 0) {
            bar.setVisibility(View.GONE);
            return;
        }
        bar.setVisibility(View.VISIBLE);
        bar.removeAllViews();
        bar.setBackground(Ui.stroke(this, Ui.WHITE, Ui.CARD_LINE, 32));

        LinearLayout.LayoutParams nl = (LinearLayout.LayoutParams) bar.getLayoutParams();
        nl.setMargins(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 14));
        bar.setLayoutParams(nl);

        final Class<?>[] cls = admin
                ? new Class<?>[]{AdminDashActivity.class, InboxActivity.class, ProfileActivity.class}
                : new Class<?>[]{HomeActivity.class, HistoryActivity.class, ProfileActivity.class};
        int[] ic = {R.drawable.ic_home, R.drawable.ic_event, R.drawable.ic_person};
        String[] lb = {"Home", "Appointments", "Profile"};

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout it = Ui.vbox(this);
            it.setGravity(Gravity.CENTER);
            it.setClickable(true);
            it.setFocusable(true);
            it.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            it.setLayoutParams(Ui.wlp(this, Ui.WRAP, 2, 0, 2, 0));
            if (i == nav) it.setBackground(Ui.rect(this, Ui.CHIP, 26));

            int col = i == nav ? 0xFF2F6FDB : Ui.SEC;
            ImageView im = Ui.icon(this, ic[i], 26, col);
            TextView t = Ui.tv(this, lb[i], 11, col, i == nav);
            t.setGravity(Gravity.CENTER);
            it.addView(im);
            it.addView(t);

            it.setOnClickListener(v -> {
                if (idx == nav) return;
                startActivity(new Intent(this, cls[idx]));
                overridePendingTransition(0, 0);
                finish();
            });
            bar.addView(it);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (badge != null && db != null && uid != -1) {
            int n = db.unread(target());
            badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        }
    }

    // =========================================================================
    // Dialogs, Toasts & Shared UI Sections
    // =========================================================================
    protected void welcomeToast() {
        if (getIntent().getBooleanExtra("login", false)) {
            int n = db.unread(target());
            if (n > 0) toast("You have " + n + " new notifications");
        }
    }

    protected void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    protected void confirm(String msg, final Runnable yes) {
        new AlertDialog.Builder(this)
                .setMessage(msg)
                .setPositiveButton("Yes", (d, w) -> yes.run())
                .setNegativeButton("No", null)
                .show();
    }

    protected TextView section(String s) {
        TextView t = Ui.tv(this, s, 17, Ui.TX, true);
        t.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 14, 0, 6));
        return t;
    }

    protected View strip(String sel, int doctorId, final Pick onPick) {
        return strip(sel, doctorId, true, onPick);
    }

    protected View strip(String sel, int doctorId, boolean showLegend, final Pick onPick) {
        LinearLayout box = Ui.vbox(this);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);

        for (int i = 0; i < 7; i++) {
            final String k = Util.addDays(i);
            boolean on = k.equals(sel);
            LinearLayout d = Ui.vbox(this);
            d.setGravity(Gravity.CENTER);
            d.setBackground(on ? Ui.blueGradient(this, 18) : Ui.rect(this, Ui.CHIP, 18));
            d.setPadding(Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10));
            d.setLayoutParams(Ui.lp(this, 50, Ui.WRAP, 0, 4, 8, 4));
            if (on) d.setElevation(Ui.dp(this, 4));

            TextView dn = Ui.tv(this, Util.dayName(k), 12, on ? Color.WHITE : Ui.SEC, false);
            dn.setGravity(Gravity.CENTER);
            TextView dm = Ui.tv(this, Util.dayNum(k), 17, on ? Color.WHITE : Ui.TX, true);
            dm.setGravity(Gravity.CENTER);
            d.addView(dn);
            d.addView(dm);

            View dot = new View(this);
            dot.setBackground(Ui.oval(db.freeSlots(k, doctorId) > 0 ? Ui.GREEN : Ui.DOT_OFF));
            dot.setLayoutParams(Ui.lp(this, 7, 7, 0, 4, 0, 0));
            d.addView(dot);

            d.setOnClickListener(v -> onPick.on(k));
            row.addView(d);
        }
        hs.addView(row);
        box.addView(hs);

        if (showLegend) {
            SpannableString sp = new SpannableString("● Available   ● Full");
            sp.setSpan(new ForegroundColorSpan(Ui.GREEN), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sp.setSpan(new ForegroundColorSpan(Ui.DOT_OFF), 14, 15, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView leg = Ui.tv(this, "", 12, Ui.SEC, false);
            leg.setText(sp);
            leg.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 2, 2, 0, 0));
            box.addView(leg);
        }
        return box;
    }

    protected View emptyState(String title, String sub) {
        LinearLayout box = Ui.vbox(this);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(0, Ui.dp(this, 56), 0, Ui.dp(this, 24));

        ImageView im = new ImageView(this);
        im.setImageDrawable(new EmptyStateDrawable());
        im.setLayoutParams(Ui.lp(this, 150, 150, 0, 0, 0, 12));
        box.addView(im);

        TextView t = Ui.tv(this, title, 18, Ui.TX, true);
        t.setGravity(Gravity.CENTER);
        box.addView(t);

        TextView s2 = Ui.tv(this, sub, 15, Ui.SEC, false);
        s2.setGravity(Gravity.CENTER);
        s2.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 24, 6, 24, 0));
        box.addView(s2);
        return box;
    }

    protected LinearLayout infoLine(int icon, String text) {
        LinearLayout r = Ui.row(this);
        r.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 8));
        r.addView(Ui.icon(this, icon, 24, 0xFF2F6FDB));
        TextView t = Ui.tv(this, text, 14, Ui.TX, false);
        t.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 0, 0, 0));
        r.addView(t);
        return r;
    }

    protected LinearLayout chipScroller() {
        return new LinearLayout(this);
    }

    protected HorizontalScrollView hscroll(LinearLayout inner) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 6));
        hs.addView(inner);
        return hs;
    }

    protected int statusKind(String s) {
        return "Confirmed".equals(s) ? 1 : "Pending".equals(s) ? 3 : 2;
    }

    protected void openBooking(int doctorId, String date, String slot) {
        Intent i = new Intent(this, BookingFormActivity.class);
        i.putExtra("doctor_id", doctorId);
        i.putExtra("date", date);
        i.putExtra("slot", slot);
        startActivity(i);
    }
}