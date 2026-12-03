package com.example.medicare.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

public class EmptyStateDrawable extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float s = Math.min(b.width(), b.height()) / 100f;
        c.save();
        c.translate(b.left + (b.width() - 100 * s) / 2f, b.top + (b.height() - 100 * s) / 2f);
        c.scale(s, s);
        p.setStyle(Paint.Style.FILL);

        p.setColor(0x33A9C8F5);
        c.drawOval(new RectF(2, 78, 98, 98), p);

        p.setColor(0xFF7FB0F2);
        c.drawRoundRect(new RectF(12, 18, 86, 82), 9, 9, p);
        p.setColor(0xFFEAF3FF);
        c.drawRoundRect(new RectF(12, 33, 86, 82), 9, 9, p);
        p.setColor(0xFF7FB0F2);
        c.drawRoundRect(new RectF(26, 8, 33, 26), 3.5f, 3.5f, p);
        c.drawRoundRect(new RectF(65, 8, 72, 26), 3.5f, 3.5f, p);

        p.setColor(0xFFB9D5FA);
        for (int r = 0; r < 3; r++) {
            for (int k = 0; k < 4; k++) {
                float x = 20 + k * 15;
                float y = 41 + r * 12;
                c.drawRoundRect(new RectF(x, y, x + 10, y + 8), 2, 2, p);
            }
        }

        p.setColor(0xFFFFFFFF);
        c.drawCircle(72, 70, 20, p);
        p.setColor(0xFF4F86DB);
        c.drawCircle(72, 70, 17, p);
        p.setColor(0xFFFFFFFF);
        c.drawCircle(72, 70, 13, p);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.2f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFF4F86DB);
        c.drawLine(72, 70, 72, 60, p);
        c.drawLine(72, 70, 79, 70, p);

        p.setStrokeWidth(2.4f);
        p.setColor(0xFF7FB0F2);
        c.drawLine(84, 12, 88, 6, p);
        c.drawLine(90, 20, 97, 17, p);
        c.restore();
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}