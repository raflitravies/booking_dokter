package com.example.medicare.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

public class AvatarDrawable extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean female;
    private final int skin;
    private final int hair;

    public AvatarDrawable(String name, boolean female) {
        int h = 0;
        for (char ch : name.toCharArray()) h += ch;
        int[] sk = {0xFFF2C9A0, 0xFFE8B98F, 0xFFD9A679, 0xFFF0C8A8};
        int[] hr = {0xFF2B2B2B, 0xFF3B2A20, 0xFF4A2C1A, 0xFF1F1F1F};
        skin = sk[h % 4];
        hair = hr[h % 4];
        this.female = female;
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float s = b.width() / 48f;
        c.save();
        c.translate(b.left, b.top);
        c.scale(s, s);

        Path clip = new Path();
        clip.addCircle(24, 24, 24, Path.Direction.CW);
        c.clipPath(clip);

        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFCFDCFF);
        c.drawRect(0, 0, 48, 48, p);

        p.setColor(0xFFFFFFFF);
        c.drawOval(new RectF(5, 33, 43, 63), p);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(0xFF4466B0);
        Path v = new Path();
        v.moveTo(20, 33);
        v.lineTo(24, 42);
        v.lineTo(28, 33);
        c.drawPath(v, p);

        p.setStyle(Paint.Style.FILL);
        if (female) {
            p.setColor(hair);
            c.drawOval(new RectF(14, 9, 34, 33), p);
        }

        p.setColor(skin);
        c.drawCircle(24, 21, 7.5f, p);

        p.setColor(hair);
        c.drawArc(new RectF(16.5f, 12, 31.5f, 26), 180, 180, true, p);
        c.restore();
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}