package com.example.medicare.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.Random;

/** Simulated QR code (not scannable), generated from a seed. */
public class QrDrawable extends Drawable {
    private static final int N = 25;
    private final boolean[][] m = new boolean[N][N];
    private final Paint p = new Paint();

    public QrDrawable(long seed) {
        Random r = new Random(seed * 31 + 7);
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                m[y][x] = r.nextBoolean();
            }
        }
        finder(0, 0);
        finder(N - 7, 0);
        finder(0, N - 7);
    }

    private void finder(int ox, int oy) {
        for (int y = -1; y <= 7; y++) {
            for (int x = -1; x <= 7; x++) {
                int xx = ox + x;
                int yy = oy + y;
                if (xx < 0 || yy < 0 || xx >= N || yy >= N) continue;
                boolean on = x >= 0 && x <= 6 && y >= 0 && y <= 6
                        && (x == 0 || x == 6 || y == 0 || y == 6 || (x >= 2 && x <= 4 && y >= 2 && y <= 4));
                m[yy][xx] = on;
            }
        }
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFFFFFFF);
        c.drawRect(b, p);

        float cell = Math.min(b.width(), b.height()) / (float) (N + 2);
        p.setColor(0xFF111827);
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                if (!m[y][x]) continue;
                float l = b.left + (x + 1) * cell;
                float t = b.top + (y + 1) * cell;
                c.drawRect(l, t, l + cell, t + cell, p);
            }
        }
    }

    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}