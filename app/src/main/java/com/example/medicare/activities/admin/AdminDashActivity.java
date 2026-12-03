package com.example.medicare.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.activities.patient.DoctorListActivity;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.ui.HeroDrawable;
import com.example.medicare.ui.LineChartView;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminDashActivity extends BaseActivity {
    private LinearLayout stats;
    private LineChartView chart;

    // =========================================================================
    // Lifecycle
    // =========================================================================
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        if (!admin) {
            finish();
            return;
        }
        page("Admin Dashboard", null, null, 0);
        welcomeToast();

        // Hero Banner
        LinearLayout hero = Ui.row(this);
        hero.setBackground(new HeroDrawable(Ui.dp(this, 22)));
        hero.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        hero.setLayoutParams(Ui.lp(this, Ui.MATCH, 132, 0, 4, 0, 12));

        FrameLayout ring = new FrameLayout(this);
        ring.setBackground(Ui.oval(0xFFFFFFFF));
        ring.setLayoutParams(Ui.lp(this, 68, 68, 0, 0, 12, 0));
        ring.addView(DoctorAvatar.view(this, "L", 62), new FrameLayout.LayoutParams(Ui.dp(this, 62), Ui.dp(this, 62), Gravity.CENTER));
        hero.addView(ring);

        LinearLayout col = Ui.vbox(this);
        col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 8, 0));
        TextView chip = Ui.tv(this, "Welcome back,", 11, Ui.PD, true);
        chip.setBackground(Ui.rect(this, 0xDDFFFFFF, 12));
        chip.setPadding(Ui.dp(this, 10), Ui.dp(this, 3), Ui.dp(this, 10), Ui.dp(this, 3));
        col.addView(chip);

        TextView title = Ui.tv(this, "Admin Panel", 22, 0xFFFFFFFF, true);
        title.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 4, 0, 2));
        col.addView(title);
        col.addView(Ui.tv(this, "Mitra Sehat Hospital · " + new SimpleDateFormat("d MMMM yyyy", Util.EN).format(new Date()), 11, 0xFFFFFFFF, false));
        hero.addView(col);
        content.addView(hero);

        // Stats Container
        stats = Ui.vbox(this);
        content.addView(stats);

        // Management Menu Section
        TextView all = Ui.tv(this, "View All  ›", 12, Ui.PD, true);
        all.setOnClickListener(v -> startActivity(new Intent(this, InboxActivity.class)));
        content.addView(head("Management Menu", all));
        content.addView(menu(R.drawable.ic_event, "Manage Patient Bookings", "View, confirm, and manage booking requests", InboxActivity.class));
        content.addView(menu(R.drawable.ic_medical, "Manage Doctors", "Add, edit, and manage doctor records", DoctorListActivity.class));

        // Weekly Summary Section
        LinearLayout range = Ui.row(this);
        range.setBackground(Ui.rect(this, Ui.LT, 16));
        range.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6));
        range.addView(Ui.icon(this, R.drawable.ic_event, 14, Ui.PD));
        String start = Util.addDays(-6);
        String end = Util.today();
        range.addView(Ui.tv(this, "  " + Util.dayNum(start) + " - " + Util.dayNum(end) + " "
                + new SimpleDateFormat("MMM yyyy", Util.EN).format(new Date()) + " ▾", 11, Ui.PD, true));
        content.addView(head("Weekly Summary", range));

        LinearLayout cc = Ui.card(this);
        chart = new LineChartView(this);
        chart.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 0, 0, 0));
        cc.addView(chart);
        content.addView(cc);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (stats == null) return;
        stats.removeAllViews();

        LinearLayout r1 = new LinearLayout(this);
        LinearLayout r2 = new LinearLayout(this);
        r1.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 0, 0, 0));
        r2.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 0, 0, 0));
        r1.addView(statCard("Total Bookings", db.countTotalBookings(), null, 0xFFEAF3FF, 0xFF3B82F6, R.drawable.ic_event, 0xFFD6E8FF, 0xFF2563EB, true));
        r1.addView(statCard("Pending Confirmation", db.countPending(), "Pending", 0xFFFFF1E8, 0xFFF97316, R.drawable.ic_clock, 0xFFFFE0CC, 0xFFEA580C, false));
        r2.addView(statCard("Confirmed", db.countConfirmed(), "Confirmed", 0xFFE9FAF1, 0xFF22C55E, R.drawable.ic_check, 0xFFC9F4DC, 0xFF15803D, true));
        r2.addView(statCard("Rejected", db.countRejected(), "Rejected", 0xFFFFECEC, 0xFFEF4444, R.drawable.ic_close, 0xFFFFD6D6, 0xFFDC2626, false));
        stats.addView(r1);
        stats.addView(r2);

        LinearLayout pc = Ui.card(this);
        pc.setBackground(Ui.rect(this, 0xFFFFF7E0, 22));
        LinearLayout pr = Ui.row(this);
        pr.addView(Ui.iconCircle(this, R.drawable.ic_wallet, 40, 0xFFF59E0B, 0xFFFFFFFF));

        LinearLayout pcol = Ui.vbox(this);
        pcol.setLayoutParams(Ui.wlp(this, Ui.WRAP, 12, 0, 8, 0));
        pcol.addView(Ui.tv(this, "Payments to verify", 14, 0xFF1E3A6B, true));
        pcol.addView(Ui.tv(this, "Refunds pending: " + db.countRefundPending(), 12, Ui.SEC, false));
        pr.addView(pcol);

        pr.addView(Ui.tv(this, String.valueOf(db.countPayToVerify()), 28, 0xFF0B1C30, true));
        pc.addView(pr);
        pc.setOnClickListener(v -> startActivity(new Intent(this, InboxActivity.class).putExtra("tab", "To Verify")));
        stats.addView(pc);

        int[] v = db.bookingsPerDay(7);
        String[] d = new String[7];
        String[] dt = new String[7];
        for (int i = 0; i < 7; i++) {
            String iso = Util.addDays(i - 6);
            d[i] = Util.dayName(iso);
            dt[i] = new SimpleDateFormat("dd/MM", Locale.US).format(Util.parse(iso));
        }
        chart.setData(v, d, dt);
    }

    // =========================================================================
    // UI Component Builders
    // =========================================================================
    private LinearLayout statCard(String label, int value, String status, int bg, int circle, int icon,
                                  int chipBg, int chipFg, boolean left) {
        long now = System.currentTimeMillis();
        long wk = 7L * 24 * 3600 * 1000;
        int cur = db.countCreated(status, now - wk, now + 1);
        int prev = db.countCreated(status, now - 2 * wk, now - wk);
        int pct = prev == 0 ? (cur > 0 ? 100 : 0) : Math.round((cur - prev) * 100f / prev);
        String txt = (pct > 0 ? "↗ +" : pct < 0 ? "↘ " : "") + pct + "%";

        LinearLayout c = Ui.card(this);
        c.setBackground(Ui.rect(this, bg, 22));
        c.setLayoutParams(Ui.wlp(this, Ui.WRAP, left ? 0 : 6, 6, left ? 6 : 0, 6));

        LinearLayout top = Ui.row(this);
        FrameLayout ic = new FrameLayout(this);
        ic.setBackground(Ui.oval(circle));
        ic.setLayoutParams(Ui.lp(this, 38, 38, 0, 0, 8, 0));

        ImageView im = new ImageView(this);
        im.setImageResource(icon);
        im.setColorFilter(0xFFFFFFFF);
        ic.addView(im, new FrameLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20), Gravity.CENTER));
        top.addView(ic);

        TextView l = Ui.tv(this, label, 12, 0xFF1E3A6B, true);
        l.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        top.addView(l);
        c.addView(top);

        LinearLayout bot = Ui.row(this);
        bot.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 0));
        bot.addView(Ui.tv(this, String.valueOf(value), 28, 0xFF0B1C30, true));
        bot.addView(Ui.space(this));

        TextView t = Ui.tv(this, txt, 11, chipFg, true);
        t.setBackground(Ui.rect(this, chipBg, 12));
        t.setPadding(Ui.dp(this, 8), Ui.dp(this, 3), Ui.dp(this, 8), Ui.dp(this, 3));
        bot.addView(t);
        c.addView(bot);
        return c;
    }

    private LinearLayout head(String title, View right) {
        LinearLayout r = Ui.row(this);
        r.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 18, 0, 6));

        View bar = new View(this);
        bar.setBackground(Ui.rect(this, Ui.PRI, 3));
        bar.setLayoutParams(Ui.lp(this, 4, 18, 0, 0, 8, 0));
        r.addView(bar);

        r.addView(Ui.tv(this, title, 16, Ui.TX, true));
        r.addView(Ui.space(this));
        if (right != null) r.addView(right);
        return r;
    }

    private LinearLayout menu(int icon, String title, String sub, final Class<?> to) {
        LinearLayout card = Ui.card(this);
        LinearLayout r = Ui.row(this);

        FrameLayout box = new FrameLayout(this);
        box.setBackground(Ui.rect(this, Ui.CHIP, 16));
        box.setLayoutParams(Ui.lp(this, 54, 54, 0, 0, 12, 0));
        ImageView im = new ImageView(this);
        im.setImageResource(icon);
        im.setColorFilter(Ui.PD);
        box.addView(im, new FrameLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28), Gravity.CENTER));
        r.addView(box);

        LinearLayout col = Ui.vbox(this);
        col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        col.addView(Ui.tv(this, title, 14, Ui.TX, true));
        col.addView(Ui.tv(this, sub, 12, Ui.SEC, false));
        r.addView(col);

        FrameLayout arrow = new FrameLayout(this);
        arrow.setBackground(Ui.oval(Ui.LT));
        arrow.setLayoutParams(Ui.lp(this, 34, 34, 8, 0, 0, 0));
        ImageView ar = new ImageView(this);
        ar.setImageResource(R.drawable.ic_back);
        ar.setRotation(180);
        ar.setColorFilter(Ui.PD);
        arrow.addView(ar, new FrameLayout.LayoutParams(Ui.dp(this, 16), Ui.dp(this, 16), Gravity.CENTER));
        r.addView(arrow);

        card.addView(r);
        card.setOnClickListener(v -> startActivity(new Intent(this, to)));
        return card;
    }
}