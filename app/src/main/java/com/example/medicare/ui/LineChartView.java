package com.example.medicare.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

public class LineChartView extends View {
    private int[] vals = new int[0];
    private String[] days = new String[0];
    private String[] dates = new String[0];

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nTxt = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LineChartView(Context c) {
        super(c);
        float d = getResources().getDisplayMetrics().density;

        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(2.2f * d);
        line.setColor(0xFF4A90E2);
        line.setStrokeCap(Paint.Cap.ROUND);

        grid.setStyle(Paint.Style.STROKE);
        grid.setStrokeWidth(1f * d);
        grid.setColor(0xFFDCE6F5);

        yTxt.setColor(0xFF4F5E81);
        yTxt.setTextSize(10 * d);
        yTxt.setTextAlign(Paint.Align.RIGHT);

        dTxt.setColor(0xFF0B1C30);
        dTxt.setTextSize(10 * d);
        dTxt.setFakeBoldText(true);
        dTxt.setTextAlign(Paint.Align.CENTER);

        nTxt.setColor(0xFF4F5E81);
        nTxt.setTextSize(9 * d);
        nTxt.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(int[] v, String[] d, String[] dt) {
        vals = v;
        days = d;
        dates = dt;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float left = 30 * d;
        float right = 14 * d;
        float padTop = 10 * d;
        float bottom = 38 * d;
        float cw = getWidth() - left - right;
        float ch = getHeight() - padTop - bottom;

        int max = 5;
        for (int v : vals) max = Math.max(max, v);
        int step = 5;
        while (max / step > 4) step += 5;
        int yMax = ((max + step - 1) / step) * step;

        for (int y = 0; y <= yMax; y += step) {
            float py = padTop + ch * (1 - (float) y / yMax);
            c.drawLine(left, py, left + cw, py, grid);
            c.drawText(String.valueOf(y), left - 8 * d, py + 4 * d, yTxt);
        }

        int n = vals.length;
        if (n == 0) return;

        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? left + cw / 2 : left + cw * i / (n - 1);
            ys[i] = padTop + ch * (1 - (float) vals[i] / yMax);
        }

        Path p = new Path();
        p.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            float mx = (xs[i - 1] + xs[i]) / 2;
            p.cubicTo(mx, ys[i - 1], mx, ys[i], xs[i], ys[i]);
        }

        Path f = new Path(p);
        f.lineTo(xs[n - 1], padTop + ch);
        f.lineTo(xs[0], padTop + ch);
        f.close();
        fill.setShader(new LinearGradient(0, padTop, 0, padTop + ch, 0x554A90E2, 0x084A90E2, Shader.TileMode.CLAMP));
        c.drawPath(f, fill);
        c.drawPath(p, line);

        for (int i = 0; i < n; i++) {
            dot.setStyle(Paint.Style.FILL);
            dot.setColor(0xFFFFFFFF);
            c.drawCircle(xs[i], ys[i], 3.6f * d, dot);
            dot.setStyle(Paint.Style.STROKE);
            dot.setStrokeWidth(1.8f * d);
            dot.setColor(0xFF4A90E2);
            c.drawCircle(xs[i], ys[i], 3.6f * d, dot);
            if (i < days.length) c.drawText(days[i], xs[i], padTop + ch + 16 * d, dTxt);
            if (i < dates.length) c.drawText(dates[i], xs[i], padTop + ch + 29 * d, nTxt);
        }
    }

    @Override
    protected void onMeasure(int w, int h) {
        int hh = (int) (190 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(MeasureSpec.getSize(w), hh);
    }
}