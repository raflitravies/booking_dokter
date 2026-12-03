package com.example.medicare.activities.patient;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.database.Models;
import com.example.medicare.ui.DoctorAvatar;
import com.example.medicare.ui.HeroDrawable;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HomeActivity extends BaseActivity {
    private LinearLayout slotsHolder;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;
        page("Hello, " + uname, null, 0);
        welcomeToast();

        // Hero Banner
        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(new HeroDrawable(Ui.dp(this, 24)));
        hero.setElevation(Ui.dp(this, 4));
        hero.setLayoutParams(Ui.lp(this, Ui.MATCH, 168, 0, 8, 0, 8));

        LinearLayout hl = Ui.vbox(this);
        hl.setPadding(Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 128), Ui.dp(this, 14));
        hl.addView(Ui.tv(this, "Healthy Living Starts Here", 20, 0xFFFFFFFF, true));

        TextView hs = Ui.tv(this, "Book specialist appointments quickly without queuing.", 13, 0xFFEAF3FF, false);
        hs.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 4, 0, 12));
        hl.addView(hs);

        MaterialButton hb = Ui.btn(this, "Book Appointment  →", 4);
        hb.setLayoutParams(Ui.lp(this, Ui.WRAP, 42, 0, 0, 0, 0));
        hb.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        hb.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        hl.addView(hb);
        hero.addView(hl);

        ImageView hi = new ImageView(this);
        hi.setImageResource(R.drawable.doc_male);
        hi.setScaleType(ImageView.ScaleType.FIT_END);
        hero.addView(hi, new FrameLayout.LayoutParams(Ui.dp(this, 120), Ui.dp(this, 148), Gravity.END | Gravity.BOTTOM));
        content.addView(hero);

        // Quick Action Card
        LinearLayout quick = Ui.card(this);
        LinearLayout qr = Ui.row(this);
        qr.addView(Ui.iconCircle(this, R.drawable.ic_medical, 48, Ui.CHIP, 0xFF2F6FDB));
        LinearLayout qc = Ui.vbox(this);
        qc.setLayoutParams(Ui.wlp(this, Ui.WRAP, 14, 0, 8, 0));
        qc.addView(Ui.tv(this, "Doctor List", 16, Ui.TX, true));
        qc.addView(Ui.tv(this, "View all specialist doctors & schedules", 13, Ui.SEC, false));
        qr.addView(qc);
        qr.addView(Ui.tv(this, "›", 24, Ui.SEC, false));
        quick.addView(qr);
        quick.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        content.addView(quick);

        // Polyclinics Section
        content.addView(section("Polyclinics"));
        String[][] p1 = {{"Cardiology", "ic_heart"}, {"Pediatrics", "ic_child"}, {"Ophthalmology", "ic_eye"}};
        String[][] p2 = {{"Neurology", "ic_brain"}, {"General", "ic_stethoscope"}, {"Dentistry", "ic_tooth"}};
        content.addView(poliRow(p1));
        content.addView(poliRow(p2));

        // Today's Practice Schedule Section (Horizontal Slide Cards)
        TextView schedTitle = section("Today's Practice Schedule");
        schedTitle.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 14, 0, 2));
        content.addView(schedTitle);

        String todayText = "Available doctors for " + new SimpleDateFormat("EEEE, d MMMM yyyy", Util.EN).format(new Date());
        TextView schedSub = Ui.tv(this, todayText, 12, Ui.SEC, false);
        schedSub.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 0, 8));
        content.addView(schedSub);

        slotsHolder = Ui.vbox(this);
        content.addView(slotsHolder);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (slotsHolder == null) return;
        drawSlots();
    }

    private LinearLayout poliRow(String[][] items) {
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < items.length; i++) {
            final String name = items[i][0];
            LinearLayout c = Ui.vbox(this);
            c.setGravity(Gravity.CENTER);
            c.setBackground(Ui.stroke(this, Ui.WHITE, Ui.CARD_LINE, 20));
            c.setElevation(Ui.dp(this, 2));
            c.setPadding(Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14));
            c.setLayoutParams(Ui.wlp(this, Ui.WRAP, i == 0 ? 0 : 4, 4, i == items.length - 1 ? 0 : 4, 4));

            int res = getResources().getIdentifier(items[i][1], "drawable", getPackageName());
            c.addView(Ui.iconCircle(this, res, 46, Ui.CHIP, 0xFF2F6FDB));

            TextView t = Ui.tv(this, name, 12, Ui.TX, true);
            t.setGravity(Gravity.CENTER);
            t.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            c.addView(t);

            c.setOnClickListener(v -> {
                Intent in = new Intent(this, DoctorListActivity.class);
                in.putExtra("poli", name);
                startActivity(in);
            });
            row.addView(c);
        }
        return row;
    }

    private void drawSlots() {
        String today = Util.today();
        slotsHolder.removeAllViews();

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);

        List<Models.Doctor> list = db.getDoctors("", "All");
        int shown = 0;
        for (final Models.Doctor d : list) {
            if (!d.active) continue;
            shown++;

            LinearLayout card = Ui.vbox(this);
            card.setBackground(Ui.stroke(this, Ui.WHITE, Ui.CARD_LINE, 22));
            card.setElevation(Ui.dp(this, 2));
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 12));
            card.setLayoutParams(Ui.lp(this, 296, Ui.WRAP, 0, 4, 12, 6));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.TOP);
            top.addView(DoctorAvatar.view(this, d.gender, 58));

            LinearLayout info = Ui.vbox(this);
            info.setLayoutParams(Ui.wlp(this, Ui.WRAP, 12, 0, 6, 0));
            info.addView(Ui.tv(this, d.name, 15, Ui.TX, true));
            info.addView(Ui.tv(this, d.spec, 12, Ui.SEC, false));
            TextView rs = Ui.tv(this, d.rs, 11, Ui.SEC, false);
            rs.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 2, 0, 0));
            info.addView(rs);
            top.addView(info);

            top.addView(Ui.tag(this, "★ " + d.rating, 1));
            card.addView(top);

            HorizontalScrollView slotScroll = new HorizontalScrollView(this);
            slotScroll.setHorizontalScrollBarEnabled(false);
            slotScroll.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));

            LinearLayout slotRow = new LinearLayout(this);
            for (final String s : d.slots) {
                boolean na = d.full() || db.unavailable(d.id, today, s);
                String label = s.replace(" - ", " – ");

                TextView pill = Ui.tv(this, label, 11, na ? Ui.SEC : 0xFF2F6FDB, !na);
                pill.setGravity(Gravity.CENTER);
                pill.setBackground(na ? Ui.rect(this, Ui.CHIP, 16) : Ui.stroke(this, Ui.CHIP, 0xFF4F86DB, 16));
                pill.setPadding(Ui.dp(this, 11), Ui.dp(this, 7), Ui.dp(this, 11), Ui.dp(this, 7));
                pill.setLayoutParams(Ui.lp(this, Ui.WRAP, Ui.WRAP, 0, 0, 6, 0));

                if (na) {
                    pill.setPaintFlags(pill.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    pill.setAlpha(0.7f);
                } else {
                    pill.setOnClickListener(v -> openBooking(d.id, today, s));
                }
                slotRow.addView(pill);
            }
            slotScroll.addView(slotRow);
            card.addView(slotScroll);

            View line = new View(this);
            line.setBackgroundColor(0xFFEAF1FB);
            line.setLayoutParams(Ui.lp(this, Ui.MATCH, 1, 0, 10, 0, 0));
            card.addView(line);

            row.addView(card);
        }

        if (shown == 0) {
            slotsHolder.addView(Ui.tv(this, "No active doctors scheduled today.", 13, Ui.SEC, false));
        } else {
            hs.addView(row);
            slotsHolder.addView(hs);
        }
    }
}