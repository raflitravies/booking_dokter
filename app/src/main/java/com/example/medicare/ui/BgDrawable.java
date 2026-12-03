package com.example.medicare.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class BgDrawable extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();

        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(
                0, 0, 0, h,
                new int[]{0xFFDDEBFF, 0xFFEEF5FF, 0xFFF6F9FF},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        ));
        c.drawRect(b, p);
        p.setShader(null);

        p.setColor(0x33BFD8FF);
        Path a = new Path();
        a.moveTo(w * 0.25f, 0);
        a.cubicTo(w * 0.35f, h * 0.10f, w * 0.75f, h * 0.05f, w, h * 0.16f);
        a.lineTo(w, 0);
        a.close();
        c.drawPath(a, p);

        p.setColor(0x26B6D0F5);
        Path d = new Path();
        d.moveTo(0, h * 0.78f);
        d.cubicTo(w * 0.30f, h * 0.70f, w * 0.60f, h * 0.90f, w, h * 0.72f);
        d.lineTo(w, h);
        d.lineTo(0, h);
        d.close();
        c.drawPath(d, p);
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}