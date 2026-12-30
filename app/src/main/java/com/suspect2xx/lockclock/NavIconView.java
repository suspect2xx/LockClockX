package com.suspect2xx.lockclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public final class NavIconView extends View {

    public static final int ICON_GALLERY = 0;
    public static final int ICON_SLIDERS = 1;
    public static final int ICON_MODULE = 2;
    public static final int ICON_FOLDER = 3;
    public static final int ICON_REFRESH = 4;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final int kind;
    private int color;

    public NavIconView(Context context, int kind, int color) {
        super(context);
        this.kind = kind;
        this.color = color;
    }

    public void setIconColor(int color) {
        this.color = color;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float s = Math.min(w, h);
        float ox = (w - s) / 2f;
        float oy = (h - s) / 2f;
        float stroke = Math.max(2f, s * 0.09f);

        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        switch (kind) {
            case ICON_GALLERY: {
                float p = s * 0.14f;
                float g = s * 0.08f;
                float box = (s - p * 2f - g) / 2f;
                float r = s * 0.10f;
                rect.set(ox + p, oy + p, ox + p + box, oy + p + box);
                canvas.drawRoundRect(rect, r, r, paint);
                rect.set(ox + p + box + g, oy + p, ox + p + box * 2f + g, oy + p + box);
                canvas.drawRoundRect(rect, r, r, paint);
                rect.set(ox + p, oy + p + box + g, ox + p + box, oy + p + box * 2f + g);
                canvas.drawRoundRect(rect, r, r, paint);
                rect.set(ox + p + box + g, oy + p + box + g, ox + p + box * 2f + g, oy + p + box * 2f + g);
                canvas.drawRoundRect(rect, r, r, paint);
                break;
            }
            case ICON_SLIDERS: {
                float l = ox + s * 0.14f;
                float r = ox + s * 0.86f;
                float y1 = oy + s * 0.28f;
                float y2 = oy + s * 0.50f;
                float y3 = oy + s * 0.72f;
                canvas.drawLine(l, y1, r, y1, paint);
                canvas.drawLine(l, y2, r, y2, paint);
                canvas.drawLine(l, y3, r, y3, paint);

                paint.setStyle(Paint.Style.FILL);
                float cr = s * 0.095f;
                canvas.drawCircle(ox + s * 0.36f, y1, cr, paint);
                canvas.drawCircle(ox + s * 0.64f, y2, cr, paint);
                canvas.drawCircle(ox + s * 0.42f, y3, cr, paint);
                break;
            }
            case ICON_MODULE: {
                float cx = w / 2f;
                float cy = h / 2f;
                float rad = s * 0.34f;
                canvas.drawCircle(cx, cy, rad, paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, s * 0.13f, paint);
                break;
            }
            case ICON_FOLDER: {
                path.reset();
                float l = ox + s * 0.10f;
                float r = ox + s * 0.90f;
                float t = oy + s * 0.20f;
                float b = oy + s * 0.82f;
                float rad = s * 0.09f;
                path.moveTo(l, t + rad);
                path.quadTo(l, t, l + rad, t);
                path.lineTo(ox + s * 0.40f, t);
                path.lineTo(ox + s * 0.50f, t + s * 0.11f);
                path.lineTo(r - rad, t + s * 0.11f);
                path.quadTo(r, t + s * 0.11f, r, t + s * 0.11f + rad);
                path.lineTo(r, b - rad);
                path.quadTo(r, b, r - rad, b);
                path.lineTo(l + rad, b);
                path.quadTo(l, b, l, b - rad);
                path.close();
                canvas.drawPath(path, paint);
                break;
            }
            case ICON_REFRESH: {
                float cx = w / 2f;
                float cy = h / 2f;
                float rad = s * 0.30f;
                rect.set(cx - rad, cy - rad, cx + rad, cy + rad);
                canvas.drawArc(rect, -40f, 290f, false, paint);
                // Crisp arrow head at arc end (~250 deg)
                double a = Math.toRadians(-40.0);
                float ax = cx + (float) Math.cos(a) * rad;
                float ay = cy + (float) Math.sin(a) * rad;
                canvas.drawLine(ax, ay, ax - s * 0.14f, ay - s * 0.02f, paint);
                canvas.drawLine(ax, ay, ax - s * 0.02f, ay - s * 0.16f, paint);
                break;
            }
        }
    }
}
