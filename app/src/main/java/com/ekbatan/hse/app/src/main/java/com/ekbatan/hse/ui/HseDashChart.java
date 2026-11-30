package com.ekbatan.hse.ui;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Safety score ring + bars. */
public class HseDashChart extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] labels = {"منابع", "یادداشت", "ریسک بالا", "رویداد باز"};
    private final int[] vals = new int[4];
    private final int[] cols = {0xFF1AA6B7, 0xFF2E9E5B, 0xFFF59E0B, 0xFFE5484D};
    public HseDashChart(Context c) { super(c); }
    public void set(int docs, int notes, int high, int open) {
        vals[0] = docs; vals[1] = notes; vals[2] = high; vals[3] = open; invalidate();
    }
    private float d(float v) { return v * getResources().getDisplayMetrics().density; }
    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) d(130));
    }
    @Override protected void onDraw(Canvas c) {
        int w = getWidth();
        int score = Math.max(0, 100 - Math.min(100, vals[2] * 10 + vals[3] * 6));
        float r = d(46), cx = d(60), cy = d(65);
        RectF rf = new RectF(cx - r, cy - r, cx + r, cy + r);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(d(12)); p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFE6EAF0); c.drawArc(rf, 0, 360, false, p);
        int sc = score >= 75 ? 0xFF2E9E5B : score >= 50 ? 0xFFF59E0B : 0xFFE5484D;
        p.setColor(sc); c.drawArc(rf, -90, 3.6f * score, false, p);
        p.setStyle(Paint.Style.FILL); p.setTextAlign(Paint.Align.CENTER);
        p.setColor(0xFF12263F); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(d(24));
        c.drawText(String.valueOf(score), cx, cy + d(4), p);
        p.setTypeface(Typeface.DEFAULT); p.setTextSize(d(10)); p.setColor(0xFF6B7788);
        c.drawText("امتیاز ایمنی", cx, cy + d(20), p);
        int max = 1; for (int v : vals) max = Math.max(max, v);
        float x0 = d(130), x1 = w - d(16), bh = d(10);
        for (int i = 0; i < 4; i++) {
            float y = d(18) + i * d(30);
            p.setTextAlign(Paint.Align.LEFT); p.setTextSize(d(11)); p.setColor(0xFF12263F);
            c.drawText(labels[i] + "  " + vals[i], x0, y, p);
            p.setColor(0xFFE6EAF0);
            c.drawRoundRect(x0, y + d(5), x1, y + d(5) + bh, d(5), d(5), p);
            p.setColor(cols[i]);
            float len = Math.max(d(8), (x1 - x0) * vals[i] / max);
            c.drawRoundRect(x0, y + d(5), x0 + len, y + d(5) + bh, d(5), d(5), p);
        }
    }
}
