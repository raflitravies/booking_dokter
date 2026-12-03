package com.example.medicare.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.medicare.R;
import com.google.android.material.button.MaterialButton;

public class Ui {

    // =========================================================================
    // Color Palette & Layout Constants
    // =========================================================================
    public static final int PRI = 0xFF4F86DB;
    public static final int PD = 0xFF2457B8;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int DARK = 0xFF1E3F8F;
    public static final int TX = 0xFF0F2A6B;
    public static final int SEC = 0xFF5D70A0;
    public static final int CHIP = 0xFFE3EEFF;
    public static final int LT = 0xFFDCE9FF;
    public static final int GBG = 0xFFD3F6E1;
    public static final int GTX = 0xFF0B7A43;
    public static final int EBG = 0xFFFFDADA;
    public static final int ETX = 0xFFC0141C;
    public static final int YBG = 0xFFFFEBC2;
    public static final int YTX = 0xFF8A5A00;
    public static final int OL = 0xFFD5E3F7;
    public static final int GREEN = 0xFF22C55E;
    public static final int RED = 0xFFDC2626;
    public static final int DOT_OFF = 0xFFC3CBE0;
    public static final int CARD_LINE = 0xFFE6EEFB;

    public static final int MATCH = -1;
    public static final int WRAP = -2;

    // =========================================================================
    // Dimension & LayoutParams Helpers
    // =========================================================================
    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static LinearLayout.LayoutParams lp(Context c, int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                w < 0 ? w : dp(c, w),
                h < 0 ? h : dp(c, h)
        );
        p.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        return p;
    }

    public static LinearLayout.LayoutParams wlp(Context c, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = lp(c, 0, h, l, t, r, b);
        p.weight = 1;
        return p;
    }

    // =========================================================================
    // Drawable Builders
    // =========================================================================
    public static GradientDrawable rect(Context c, int color, float rDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, rDp));
        return g;
    }

    public static GradientDrawable stroke(Context c, int fill, int line, float rDp) {
        GradientDrawable g = rect(c, fill, rDp);
        g.setStroke(dp(c, 1), line);
        return g;
    }

    public static GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    public static GradientDrawable gradient(Context c, int from, int to, float rDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{from, to}
        );
        g.setCornerRadius(dp(c, rDp));
        return g;
    }

    public static GradientDrawable blueGradient(Context c, float rDp) {
        return gradient(c, 0xFF3F77D1, 0xFF5E9CEF, rDp);
    }

    // =========================================================================
    // Container Builders
    // =========================================================================
    public static LinearLayout vbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = vbox(c);
        l.setBackground(stroke(c, WHITE, CARD_LINE, 22));
        l.setPadding(dp(c, 16), dp(c, 16), dp(c, 16), dp(c, 16));
        l.setElevation(dp(c, 2));
        l.setLayoutParams(lp(c, MATCH, WRAP, 0, 6, 0, 6));
        return l;
    }

    public static View space(Context c) {
        View v = new View(c);
        v.setLayoutParams(wlp(c, 1, 0, 0, 0, 0));
        return v;
    }

    // =========================================================================
    // Text, Button, Chip & Badge Components
    // =========================================================================
    public static TextView tv(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    public static MaterialButton btn(Context c, String s, int kind) {
        MaterialButton b = new MaterialButton(c);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        b.setCornerRadius(dp(c, 28));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        b.setMinHeight(dp(c, 52));
        b.setElevation(0);

        int bg = PRI;
        int fg = WHITE;
        switch (kind) {
            case 1:
                bg = CHIP;
                fg = 0xFF2F6FDB;
                break;
            case 2:
                bg = 0xFFFFD9D9;
                fg = ETX;
                break;
            case 3:
                bg = 0xFF16A36A;
                break;
            case 4:
                bg = WHITE;
                fg = 0xFF2F6FDB;
                b.setStrokeColor(ColorStateList.valueOf(OL));
                b.setStrokeWidth(dp(c, 1));
                break;
            case 5:
                bg = 0;
                b.setStrokeColor(ColorStateList.valueOf(WHITE));
                b.setStrokeWidth(dp(c, 2));
                break;
        }

        b.setBackgroundTintList(ColorStateList.valueOf(bg));
        b.setTextColor(fg);
        b.setLayoutParams(lp(c, MATCH, WRAP, 0, 8, 0, 0));
        return b;
    }

    public static void disable(View v) {
        v.setEnabled(false);
        v.setAlpha(0.45f);
    }

    public static TextView tag(Context c, String s, int kind) {
        int[][] col = {{LT, PD}, {GBG, GTX}, {EBG, ETX}, {YBG, YTX}};
        TextView t = tv(c, s, 11, col[kind][1], true);
        t.setBackground(rect(c, col[kind][0], 12));
        t.setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4));
        return t;
    }

    public static TextView chip(Context c, String s, boolean on) {
        TextView t = tv(c, s, 13, on ? WHITE : TX, on);
        t.setBackground(rect(c, on ? PRI : CHIP, 22));
        t.setPadding(dp(c, 16), dp(c, 9), dp(c, 16), dp(c, 9));
        t.setLayoutParams(lp(c, WRAP, WRAP, 0, 0, 8, 0));
        return t;
    }

    // =========================================================================
    // Icon & Avatar Helpers
    // =========================================================================
    public static ImageView icon(Context c, int res, int sizeDp, int tint) {
        ImageView i = new ImageView(c);
        i.setImageResource(res);
        i.setColorFilter(tint);
        i.setLayoutParams(lp(c, sizeDp, sizeDp, 0, 0, 0, 0));
        return i;
    }

    public static FrameLayout iconCircle(Context c, int res, int boxDp, int bg, int tint) {
        FrameLayout f = new FrameLayout(c);
        f.setBackground(oval(bg));
        f.setLayoutParams(lp(c, boxDp, boxDp, 0, 0, 0, 0));

        ImageView im = new ImageView(c);
        im.setImageResource(res);
        im.setColorFilter(tint);
        int s = Math.round(boxDp * 0.5f);
        f.addView(im, new FrameLayout.LayoutParams(dp(c, s), dp(c, s), Gravity.CENTER));
        return f;
    }

    public static ImageView avatar(Context c, String name, boolean female, int sizeDp) {
        ImageView i = new ImageView(c);
        i.setImageResource(female ? R.drawable.pat_female : R.drawable.pat_male);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        i.setLayoutParams(lp(c, sizeDp, sizeDp, 0, 0, 0, 0));
        return i;
    }

    public static void drawStart(TextView t, int res, int tint) {
        Drawable d = ContextCompat.getDrawable(t.getContext(), res).mutate();
        d.setTint(tint);
        t.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null);
        t.setCompoundDrawablePadding(dp(t.getContext(), 10));
    }

    // =========================================================================
    // Form Input Helpers
    // =========================================================================
    public static EditText input(Context c, String hint, int type) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setInputType(type);
        boolean multi = type == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        e.setSingleLine(!multi);
        e.setTextSize(14);
        e.setTextColor(TX);
        e.setHintTextColor(0xFF8A99BD);
        e.setBackground(stroke(c, WHITE, OL, 26));
        e.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        e.setLayoutParams(lp(c, MATCH, 52, 0, 5, 0, 5));
        return e;
    }

    public static void styleSpinner(Context c, Spinner s) {
        s.setBackground(stroke(c, WHITE, OL, 26));
        s.setPadding(dp(c, 8), 0, dp(c, 8), 0);
        s.setLayoutParams(lp(c, MATCH, 52, 0, 5, 0, 5));
    }
}