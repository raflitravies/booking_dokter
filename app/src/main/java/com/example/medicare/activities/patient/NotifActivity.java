package com.example.medicare.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.medicare.R;
import com.example.medicare.activities.admin.InboxActivity;
import com.example.medicare.database.Models;
import com.example.medicare.utils.BaseActivity;
import com.example.medicare.utils.Ui;
import com.example.medicare.utils.Util;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NotifActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!requireLogin()) return;

        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(0x66000000);
        screen.setOnClickListener(v -> finish());

        LinearLayout root = Ui.vbox(this);
        root.setClickable(true);
        root.setBackground(Ui.rect(this, Ui.WHITE, 28));
        root.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 32));

        View handle = new View(this);
        handle.setBackground(Ui.rect(this, 0xFFD1D5DB, 4));
        handle.setLayoutParams(Ui.lp(this, 40, 4, 0, 0, 0, 16));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) handle.getLayoutParams();
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(handle);

        LinearLayout header = Ui.row(this);
        TextView title = Ui.tv(this, "Notifications", 18, Ui.TX, true);
        title.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 0, 0));
        header.addView(title);

        TextView close = Ui.tv(this, "Close", 14, Ui.PRI, true);
        close.setOnClickListener(v -> finish());
        header.addView(close);
        root.addView(header);

        View divider = new View(this);
        divider.setBackgroundColor(0xFFE6EEFB);
        divider.setLayoutParams(Ui.lp(this, Ui.MATCH, 1, 0, 12, 0, 12));
        root.addView(divider);

        LinearLayout content = Ui.vbox(this);
        final int maxH = Ui.dp(this, 380);
        ScrollView sv = new ScrollView(this) {
            @Override
            protected void onMeasure(int w, int h) {
                super.onMeasure(w, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST));
            }
        };
        sv.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sv.setLayoutParams(Ui.lp(this, Ui.MATCH, Ui.WRAP, 0, 0, 0, 0));
        root.addView(sv);

        List<Models.Notif> list = db.getNotifs(target());
        Set<Integer> fresh = new HashSet<>();
        for (Models.Notif n : list) {
            if (!n.read) fresh.add(n.id);
        }
        db.markAllRead(target());

        if (list.isEmpty()) {
            content.addView(emptyState("No Notifications", "You'll be notified when there are updates."));
        } else {
            for (Models.Notif n : list) {
                LinearLayout c = Ui.card(this);
                if (fresh.contains(n.id)) c.setBackground(Ui.stroke(this, Ui.WHITE, Ui.PRI, 20));
                LinearLayout r = Ui.row(this);

                FrameLayout ic = new FrameLayout(this);
                ic.setBackground(Ui.oval(Ui.CHIP));
                ic.setLayoutParams(Ui.lp(this, 40, 40, 0, 0, 12, 0));
                ImageView im = new ImageView(this);
                im.setImageResource(R.drawable.ic_bell);
                im.setColorFilter(Ui.PD);
                ic.addView(im, new FrameLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22), Gravity.CENTER));
                r.addView(ic);

                LinearLayout col = Ui.vbox(this);
                col.setLayoutParams(Ui.wlp(this, Ui.WRAP, 0, 0, 8, 0));
                col.addView(Ui.tv(this, n.text, 13, Ui.TX, false));
                col.addView(Ui.tv(this, Util.fmtNotif(n.ts), 11, Ui.SEC, false));
                r.addView(col);

                if (Util.isToday(n.ts)) {
                    if (fresh.contains(n.id)) r.addView(Ui.tag(this, "New", 2));
                } else {
                    r.addView(Ui.tag(this, Util.shortDate(n.ts), 0));
                }

                c.addView(r);
                c.setOnClickListener(v -> {
                    startActivity(new Intent(this, admin ? InboxActivity.class : HistoryActivity.class));
                    finish();
                });
                content.addView(c);
            }
        }

        screen.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        setContentView(screen);
    }
}