package com.example.medicare.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.medicare.utils.Ui;

public class GenderPicker extends LinearLayout {
    private final CheckBox cbL;
    private final CheckBox cbP;

    public GenderPicker(Context c) {
        super(c);
        setOrientation(VERTICAL);
        int d8 = Ui.dp(c, 8);
        int d12 = Ui.dp(c, 12);

        TextView label = Ui.tv(c, "Gender", 13, 0xFF0B1C30, true);
        label.setPadding(Ui.dp(c, 6), 0, 0, d8);
        addView(label);

        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        cbL = box(c, "Male");
        cbP = box(c, "Female");
        row.addView(cbL, new LayoutParams(0, Ui.dp(c, 52), 1f));
        View gap = new View(c);
        row.addView(gap, new LayoutParams(d12, 1));
        row.addView(cbP, new LayoutParams(0, Ui.dp(c, 52), 1f));
        addView(row);

        cbL.setOnCheckedChangeListener((b, on) -> {
            if (on) cbP.setChecked(false);
            style(cbL);
            style(cbP);
        });
        cbP.setOnCheckedChangeListener((b, on) -> {
            if (on) cbL.setChecked(false);
            style(cbL);
            style(cbP);
        });
        style(cbL);
        style(cbP);
    }

    private CheckBox box(Context c, String t) {
        CheckBox cb = new CheckBox(c);
        cb.setText(t);
        cb.setTextSize(14);
        cb.setPadding(Ui.dp(c, 6), 0, Ui.dp(c, 6), 0);
        cb.setButtonTintList(ColorStateList.valueOf(0xFF2F6FDB));
        return cb;
    }

    private void style(CheckBox cb) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(Ui.dp(getContext(), 26));
        g.setColor(cb.isChecked() ? 0xFFE3EEFF : Color.WHITE);
        g.setStroke(Ui.dp(getContext(), 1), cb.isChecked() ? 0xFF2F6FDB : 0xFFD5E3F7);
        cb.setBackground(g);
        cb.setTextColor(cb.isChecked() ? 0xFF1E3A6B : 0xFF4F5E81);
    }

    public String get() {
        return cbP.isChecked() ? "P" : cbL.isChecked() ? "L" : null;
    }

    public void set(String gender) {
        cbL.setChecked(!"P".equals(gender));
        cbP.setChecked("P".equals(gender));
    }
}