package com.ekbatan.hse.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Simple vector line icons drawn with Canvas (no emoji, no image files). */
public final class HseIcons extends Drawable {
    private final String kind;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HseIcons(String kind, int color) {
        this.kind = kind == null ? "" : kind;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override public void draw(Canvas c) {
        float w = getBounds().width(), h = getBounds().height();
        float u = Math.min(w, h) / 24f;
        c.save();
        c.translate(getBounds().left + (w - 24 * u) / 2f, getBounds().top + (h - 24 * u) / 2f);
        c.scale(u, u);
        p.setStrokeWidth(1.9f);
        p.setStyle(Paint.Style.STROKE);
        Path a = new Path();
        switch (kind) {
            case "vision-ai": // camera
                c.drawRoundRect(new RectF(3, 7, 21, 20), 3, 3, p);
                c.drawCircle(12, 13.5f, 3.5f, p);
                a.moveTo(8, 7); a.lineTo(9.5f, 4); a.lineTo(14.5f, 4); a.lineTo(16, 7); c.drawPath(a, p); break;
            case "risk": // warning triangle
                a.moveTo(12, 3.5f); a.lineTo(21.5f, 20); a.lineTo(2.5f, 20); a.close(); c.drawPath(a, p);
                c.drawLine(12, 10, 12, 14.5f, p); c.drawPoint(12, 17.3f, p); break;
            case "risk-methods": // bars
                c.drawLine(5, 20, 5, 12, p); c.drawLine(12, 20, 12, 5, p); c.drawLine(19, 20, 19, 9, p);
                c.drawLine(3, 21, 21, 21, p); break;
            case "inspection": // clipboard check
                c.drawRoundRect(new RectF(5, 4, 19, 21), 2.5f, 2.5f, p);
                c.drawRect(9, 2.5f, 15, 6, p);
                a.moveTo(8.5f, 13); a.lineTo(11, 15.5f); a.lineTo(15.5f, 10.5f); c.drawPath(a, p); break;
            case "templates": // document
                a.moveTo(6, 3); a.lineTo(14, 3); a.lineTo(19, 8); a.lineTo(19, 21); a.lineTo(6, 21); a.close(); c.drawPath(a, p);
                c.drawLine(9, 13, 16, 13, p); c.drawLine(9, 17, 16, 17, p); break;
            case "knowledge": // bulb
                c.drawCircle(12, 10, 6, p);
                c.drawLine(9.5f, 19, 14.5f, 19, p); c.drawLine(10.5f, 22, 13.5f, 22, p); break;
            case "hse-tools": // wrench-like sliders
                c.drawLine(4, 7, 20, 7, p); c.drawLine(4, 12, 20, 12, p); c.drawLine(4, 17, 20, 17, p);
                c.drawCircle(9, 7, 2, p); c.drawCircle(15, 12, 2, p); c.drawCircle(8, 17, 2, p); break;
            case "library": // book
                c.drawRoundRect(new RectF(5, 3.5f, 19, 20.5f), 2, 2, p);
                c.drawLine(9, 3.5f, 9, 20.5f, p); c.drawLine(12, 8, 16, 8, p); break;
            case "notes": // pencil/note
                c.drawRoundRect(new RectF(4, 4, 20, 20), 3, 3, p);
                c.drawLine(8, 9, 16, 9, p); c.drawLine(8, 13, 16, 13, p); c.drawLine(8, 17, 12, 17, p); break;
            case "reminder": // bell
                a.moveTo(6, 17); a.lineTo(6, 11); a.cubicTo(6, 4, 18, 4, 18, 11); a.lineTo(18, 17); a.close(); c.drawPath(a, p);
                c.drawLine(4.5f, 17, 19.5f, 17, p); c.drawLine(10.5f, 20.5f, 13.5f, 20.5f, p); break;
            case "incident": // flag
                c.drawLine(6, 21, 6, 3.5f, p);
                a.moveTo(6, 4.5f); a.lineTo(19, 4.5f); a.lineTo(16, 9); a.lineTo(19, 13.5f); a.lineTo(6, 13.5f); c.drawPath(a, p); break;
            case "glossary": // A with underline
                a.moveTo(5, 19); a.lineTo(12, 4); a.lineTo(19, 19); c.drawPath(a, p);
                c.drawLine(8, 14, 16, 14, p); break;
            case "risk_library": // layers
                a.moveTo(12, 3.5f); a.lineTo(21, 8.5f); a.lineTo(12, 13.5f); a.lineTo(3, 8.5f); a.close(); c.drawPath(a, p);
                a.reset(); a.moveTo(3, 13); a.lineTo(12, 18); a.lineTo(21, 13); c.drawPath(a, p); break;
            case "backup": // cloud-less: arrow into tray
                c.drawLine(12, 4, 12, 15, p);
                a.moveTo(7.5f, 10.5f); a.lineTo(12, 15); a.lineTo(16.5f, 10.5f); c.drawPath(a, p);
                a.reset(); a.moveTo(4, 17); a.lineTo(4, 20.5f); a.lineTo(20, 20.5f); a.lineTo(20, 17); c.drawPath(a, p); break;
            case "permit": case "training":
                c.drawRoundRect(new RectF(5, 3.5f, 19, 20.5f), 2, 2, p);
                c.drawLine(8.5f, 9, 15.5f, 9, p); c.drawLine(8.5f, 13, 15.5f, 13, p); c.drawLine(8.5f, 17, 12.5f, 17, p); break;
            case "toolbox": case "observation":
                c.drawCircle(9, 8, 3, p); c.drawCircle(17, 9, 2.4f, p);
                a.moveTo(3.5f, 19); a.lineTo(3.5f, 17); a.lineTo(14.5f, 17); a.lineTo(14.5f, 19); c.drawPath(a, p); break;
            case "ppe": case "msds":
                a.moveTo(12, 3.5f); a.lineTo(19.5f, 6.5f); a.lineTo(19.5f, 12); a.lineTo(12, 20.5f); a.lineTo(4.5f, 12); a.lineTo(4.5f, 6.5f); a.close(); c.drawPath(a, p); break;
            case "kpi":
                c.drawLine(4, 20, 20, 20, p); c.drawLine(7, 20, 7, 13, p); c.drawLine(12, 20, 12, 8, p); c.drawLine(17, 20, 17, 4.5f, p); break;
            case "emergency":
                c.drawCircle(12, 12, 8.5f, p); c.drawLine(12, 7.5f, 12, 16.5f, p); c.drawLine(7.5f, 12, 16.5f, 12, p); break;
            case "support": // chat bubble
                a.moveTo(4, 5); a.lineTo(20, 5); a.lineTo(20, 16); a.lineTo(11, 16); a.lineTo(6.5f, 20); a.lineTo(6.5f, 16); a.lineTo(4, 16); a.close(); c.drawPath(a, p);
                break;
            default: // home
                a.moveTo(3.5f, 11); a.lineTo(12, 3.5f); a.lineTo(20.5f, 11); c.drawPath(a, p);
                a.reset(); a.moveTo(6, 10); a.lineTo(6, 20.5f); a.lineTo(18, 20.5f); a.lineTo(18, 10); c.drawPath(a, p);
        }
        c.restore();
    }
    @Override public void setAlpha(int x) { p.setAlpha(x); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
