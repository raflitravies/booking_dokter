package com.example.medicare;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends BaseActivity {
    private static final int BLUE = 0xFF2F6FDB;
    private String sel;
    private LinearLayout stripHolder, docsHolder;
    private TextView tvMonth, tvDaySub;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        page("MediCare", null, null, 0);
        sel = Util.today();
        welcomeToast();

        TextView search = Ui.tv(this, "Search doctor, specialty, or clinic...", 14, 0xFF7C8DB5, false);
        search.setBackground(Ui.stroke(this, Ui.WHITE, Ui.CARD_LINE, 28));
        search.setElevation(Ui.dp(this, 2));
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(Ui.dp(this, 20), 0, Ui.dp(this, 16), 0);
        search.setLayoutParams(Ui.lp(this, Ui.MATCH, 54, 0, 8, 0, 4));
        Ui.drawStart(search, R.drawable.ic_search, BLUE);
        search.setCompoundDrawablePadding(Ui.dp(this, 14));
        search.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        content.addView(search);

        LinearLayout h = Ui.row(this);
        h.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 16, 0, 8));
        h.addView(Ui.tv(this, "Categories", 19, Ui.TX, true));
        h.addView(Ui.space(this));
        TextView all = Ui.tv(this, "View All  ›", 13, BLUE, true);
        all.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        h.addView(all);
        content.addView(h);

        final String[] poli = {"Dentistry", "Cardiology", "Ophthalmology", "Pediatrics", "Neurology", "General"};
        final int[] ic = {R.drawable.ic_tooth, R.drawable.ic_heart, R.drawable.ic_eye, R.drawable.ic_mood, R.drawable.ic_brain, R.drawable.ic_medical};
        for (int r = 0; r < 2; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 4, 0, 4));
            for (int k = 0; k < 3; k++) {
                final String name = poli[r * 3 + k];
                LinearLayout it = Ui.vbox(this);
                it.setGravity(Gravity.CENTER);
                it.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 4, 0, 4));
                FrameLayout circle = new FrameLayout(this);
                circle.setBackground(Ui.oval(Ui.CHIP));
                circle.setLayoutParams(Ui.lp(this, 68, 68, 0, 0, 0, 6));
                ImageView im = new ImageView(this);
                im.setImageResource(ic[r * 3 + k]);
                im.setColorFilter(0xFF1F55C7);
                circle.addView(im, new FrameLayout.LayoutParams(Ui.dp(this, 32), Ui.dp(this, 32), Gravity.CENTER));
                it.addView(circle);
                TextView tvName = Ui.tv(this, name, 13, Ui.TX, false);
                tvName.setGravity(Gravity.CENTER);
                it.addView(tvName);
                it.setOnClickListener(v -> {
                    Intent i = new Intent(this, DoctorListActivity.class);
                    i.putExtra("poli", name);
                    startActivity(i);
                });
                line.addView(it);
            }
            content.addView(line);
        }

        LinearLayout dh = Ui.row(this);
        dh.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 18, 0, 6));
        dh.addView(Ui.tv(this, "Select Day", 19, Ui.TX, true));
        dh.addView(Ui.space(this));
        tvMonth = Ui.tv(this, "", 13, BLUE, true);
        dh.addView(tvMonth);
        content.addView(dh);
        stripHolder = Ui.vbox(this);
        content.addView(stripHolder);

        content.addView(section("Today's Practice Schedule"));
        tvDaySub = Ui.tv(this, "", 13, Ui.SEC, false);
        content.addView(tvDaySub);
        docsHolder = Ui.vbox(this);
        content.addView(docsHolder);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null && stripHolder != null) render();
    }

    private void styleSlot(TextView p, boolean na, boolean on) {
        p.setBackground(on ? Ui.blueGradient(this, 22) : Ui.rect(this, Ui.CHIP, 22));
        p.setTextColor(on ? Color.WHITE : na ? 0xFF8A99BD : Ui.TX);
    }

    private void render() {
        tvMonth.setText(Util.monthYear(sel));
        tvDaySub.setText("Available doctors for " + Util.fmtDate(sel));
        stripHolder.removeAllViews();
        stripHolder.addView(strip(sel, 0, false, iso -> { sel = iso; render(); }));

        docsHolder.removeAllViews();
        List<Models.Doctor> activeDocs = new ArrayList<>();
        for (Models.Doctor d : db.getDoctors("", "All")) {
            if (d.active) activeDocs.add(d);
            if (activeDocs.size() >= 5) break;
        }
        final int n = activeDocs.size();
        if (n == 0) {
            docsHolder.addView(Ui.tv(this, "No doctors practicing at the moment.", 13, Ui.SEC, false));
            return;
        }
        final int cardW = getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 36 + 30);
        final int step = cardW + Ui.dp(this, 12);

        final HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        hs.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 6, 0, 4));
        LinearLayout row = Ui.row(this);
        row.setGravity(Gravity.TOP);

        final View[] dots = new View[n];
        LinearLayout dotsRow = Ui.row(this);
        dotsRow.setGravity(Gravity.CENTER);
        dotsRow.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 8, 0, 8));

        for (int i = 0; i < n; i++) {
            final Models.Doctor d = activeDocs.get(i);
            LinearLayout c = Ui.card(this);
            c.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
            LinearLayout.LayoutParams cl = Ui.lp(this, 0, Ui.WRAP, 0, 4, 12, 8);
            cl.width = cardW;
            c.setLayoutParams(cl);

            LinearLayout top = Ui.row(this);
            top.setGravity(Gravity.TOP);
            top.addView(DoctorAvatar.view(this, d.gender, 76));
            LinearLayout col = Ui.vbox(this);
            col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 2, 8, 0));
            col.addView(Ui.tv(this, d.name, 16, Ui.TX, true));
            col.addView(Ui.tv(this, d.spec, 13, Ui.SEC, false));
            col.addView(Ui.tv(this, d.rs, 13, Ui.SEC, false));
            top.addView(col);
            TextView rate = Ui.tv(this, "★ " + d.rating, 13, Ui.GTX, true);
            rate.setBackground(Ui.rect(this, Ui.GBG, 16));
            rate.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
            top.addView(rate);
            c.addView(top);

            final List<TextView> pills = new ArrayList<>();
            final List<String> slotNames = new ArrayList<>();
            final List<Boolean> slotNa = new ArrayList<>();
            final String[] pick = {""};
            LinearLayout pr = new LinearLayout(this);
            pr.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 14, 0, 12));
            for (int k = 0; k < d.slots.size(); k++) {
                final String s = d.slots.get(k);
                final boolean na = db.unavailable(d.id, sel, s);
                if (!na && pick[0].isEmpty()) pick[0] = s;
                TextView p = Ui.tv(this, s.replace(" - ", " – "), 12, Ui.TX, true);
                p.setGravity(Gravity.CENTER);
                p.setSingleLine(true);
                p.setLayoutParams(Ui.wlp(this, 42, 0, 0, k == d.slots.size() - 1 ? 0 : 6, 0));
                if (na) p.setPaintFlags(p.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                pills.add(p);
                slotNames.add(s);
                slotNa.add(na);
                pr.addView(p);
            }
            final Runnable paint = () -> {
                for (int k = 0; k < pills.size(); k++)
                    styleSlot(pills.get(k), slotNa.get(k), slotNames.get(k).equals(pick[0]));
            };
            paint.run();
            for (int k = 0; k < pills.size(); k++) {
                final int kk = k;
                if (!slotNa.get(k)) pills.get(k).setOnClickListener(v -> { pick[0] = slotNames.get(kk); paint.run(); });
            }
            c.addView(pr);

            View line = new View(this);
            line.setBackgroundColor(Ui.CARD_LINE);
            line.setLayoutParams(Ui.lp(this, Ui.MATCH, 1, 0, 0, 0, 12));
            c.addView(line);

            LinearLayout bot = Ui.row(this);
            LinearLayout fee = Ui.vbox(this);
            fee.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 8, 0));
            fee.addView(Ui.tv(this, "Consultation Fee", 12, Ui.SEC, false));
            fee.addView(Ui.tv(this, Util.rupiah(d.fee), 19, Ui.TX, true));
            bot.addView(fee);

            LinearLayout btn = Ui.row(this);
            btn.setGravity(Gravity.CENTER);
            btn.setBackground(Ui.blueGradient(this, 28));
            btn.setElevation(Ui.dp(this, 4));
            btn.setLayoutParams(Ui.lp(this, 168, 54, 0, 0, 0, 0));
            btn.addView(Ui.icon(this, R.drawable.ic_event, 22, Color.WHITE));
            TextView bt = Ui.tv(this, d.full() ? "Full Quota" : "Book Appointment", 15, Color.WHITE, true);
            bt.setPadding(Ui.dp(this, 10), 0, 0, 0);
            btn.addView(bt);
            if (d.full()) Ui.disable(btn);
            else btn.setOnClickListener(v -> openBooking(d.id, sel, pick[0]));
            bot.addView(btn);
            c.addView(bot);

            row.addView(c);

            View dot = new View(this);
            dot.setBackground(Ui.oval(i == 0 ? 0xFF2F6FDB : 0xFFC9D6EE));
            dot.setLayoutParams(Ui.lp(this, 9, 9, 4, 0, 4, 0));
            dotsRow.addView(dot);
            dots[i] = dot;
        }
        hs.addView(row);
        docsHolder.addView(hs);
        if (n > 1) {
            docsHolder.addView(dotsRow);
            hs.getViewTreeObserver().addOnScrollChangedListener(() -> {
                int page = Math.round((float) hs.getScrollX() / step);
                if (page < 0) page = 0;
                if (page >= n) page = n - 1;
                for (int i = 0; i < n; i++) dots[i].setBackground(Ui.oval(i == page ? 0xFF2F6FDB : 0xFFC9D6EE));
            });
        }
    }
}
