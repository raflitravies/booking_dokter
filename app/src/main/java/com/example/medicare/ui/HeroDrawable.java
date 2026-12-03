package com.example.medicare.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class HeroDrawable extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;

    public HeroDrawable(float radiusPx) {
        radius = radiusPx;
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();

        c.save();
        c.translate(b.left, b.top);
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, w, h), radius, radius, Path.Direction.CW);
        c.clipPath(clip);

        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(
                0, 0, w, 0,
                new int[]{0xFF2F7BD6, 0xFF5AA6EE},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        c.restore();
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}