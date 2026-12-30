package com.suspect2xx.lockclock;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.util.TypedValue;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class CustomClockView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ClockConfig config;
    private float darkAmount = 0f; // 0 = Lockscreen, 1 = AOD
    private boolean miniMode = false;

    private static final String[][] DIGITS_5X7 = {
            {"01110", "10001", "10011", "10101", "11001", "10001", "01110"}, // 0
            {"00100", "01100", "00100", "00100", "00100", "00100", "01110"}, // 1
            {"01110", "10001", "00001", "00110", "01000", "10000", "11111"}, // 2
            {"01110", "10001", "00001", "00110", "00001", "10001", "01110"}, // 3
            {"00010", "00110", "01010", "10010", "11111", "00010", "00010"}, // 4
            {"11111", "10000", "11110", "00001", "00001", "10001", "01110"}, // 5
            {"00110", "01000", "10000", "11110", "10001", "10001", "01110"}, // 6
            {"11111", "00001", "00010", "00100", "01000", "01000", "01000"}, // 7
            {"01110", "10001", "10001", "01110", "10001", "10001", "01110"}, // 8
            {"01110", "10001", "10001", "01111", "00001", "00010", "01100"}  // 9
    };
    private static final String[] COLON_2X7 = {"00", "00", "10", "00", "10", "00", "00"};

    public CustomClockView(Context context, ClockConfig config) {
        super(context);
        this.config = config != null ? config : new ClockConfig();
    }

    public void setMiniMode(boolean miniMode) {
        this.miniMode = miniMode;
        requestLayout();
        invalidate();
    }

    public void setConfig(ClockConfig config) {
        this.config = config != null ? config : new ClockConfig();
        requestLayout();
        invalidate();
    }

    public void setDarkAmount(float darkAmount) {
        this.darkAmount = Math.max(0f, Math.min(1f, darkAmount));
        invalidate();
    }

    public void refreshTime() {
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (miniMode) {
            setMeasuredDimension(width, Math.round(dp(92)));
            return;
        }
        float scale = clampScale(config.scalePercent);
        float stretch = clampStretch(config.stretchPercent);
        String st = config.style != null ? config.style : "oneplus_tall";
        int baseDp;
        if ("pixel_dynamic".equals(st) || "pixel_overlap".equals(st) || "hyper_rhombus".equals(st) || "nothing_analog".equals(st)) {
            baseDp = 212;
        } else if ("oneplus_tall".equals(st) || "hyper_magazine".equals(st) || "oneplus_editorial".equals(st)) {
            baseDp = 200;
        } else {
            baseDp = 152;
        }
        int height = Math.round(dp(baseDp) * scale * Math.max(0.9f, Math.min(1.35f, stretch)));
        setMeasuredDimension(width, Math.max(Math.round(dp(96)), height));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        Calendar cal = Calendar.getInstance();
        int hour24 = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int hour = config.is24h ? hour24 : (hour24 % 12 == 0 ? 12 : hour24 % 12);

        String hh = String.format(Locale.US, "%02d", hour);
        String mm = String.format(Locale.US, "%02d", minute);
        String meta = miniMode ? "" : buildMetaLine(cal.getTime());

        float shiftX = 0f;
        float shiftY = 0f;
        if (!miniMode && config.aodBurnInShift && darkAmount > 0.3f) {
            shiftX = ((minute % 7) - 3) * dp(2.2f) * darkAmount;
            shiftY = (((hour24 + minute) % 5) - 2) * dp(2.4f) * darkAmount;
        }

        float scale = miniMode ? 0.50f : clampScale(config.scalePercent);
        float stretch = miniMode ? 1.0f : clampStretch(config.stretchPercent);
        boolean centered = miniMode || !ClockConfig.ALIGN_LEFT.equals(config.align);

        int alpha = Math.round(255 * (1f - 0.28f * darkAmount));
        int primary = blendToWhite(config.accentColor, darkAmount * 0.42f, alpha);
        int subtle = Color.argb(Math.round(alpha * 0.80f), 255, 255, 255);
        int opRed = Color.argb(alpha, 235, 0, 40);

        canvas.save();
        canvas.translate(shiftX, shiftY);

        String st = config.style != null ? config.style : "oneplus_tall";
        switch (st) {
            case "pixel_dynamic":
                drawStacked(canvas, w, h, hh, mm, meta, primary, subtle, scale, stretch, centered, "sans-serif-medium", false);
                break;
            case "pixel_overlap":
                drawPixelOverlap(canvas, w, h, hh, mm, meta, primary, subtle, scale, stretch, centered);
                break;
            case "pixel_inflate":
                drawPixelInflate(canvas, w, h, hh, mm, meta, primary, subtle, scale, stretch, centered);
                break;
            case "pixel_flex":
                drawHorizontal(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, stretch, centered,
                        tfRegular(), 66f, -0.02f, false);
                break;
            case "pixel_minimal":
            case "minimal_line":
                drawHorizontal(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, stretch, centered,
                        tfLight(), 68f, 0.02f, true);
                break;

            case "oneplus_tall":
                drawStretched(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, 0.62f, 1.56f * stretch, centered, 76f);
                break;
            case "oneplus_red":
                drawOnePlusRed(canvas, w, h, hh, mm, meta, opRed, subtle, scale, stretch, centered);
                break;
            case "oneplus_editorial":
                drawOnePlusEditorial(canvas, w, h, hh, mm, cal.getTime(), primary, subtle, scale, stretch, centered);
                break;
            case "oneplus_horizon":
                drawStretched(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, 1.24f, 0.88f * stretch, centered, 54f);
                break;

            case "nothing_dot":
                drawNothingDot(canvas, w, h, hh, mm, meta, primary, subtle, scale, centered);
                break;
            case "nothing_analog":
                drawNothingAnalog(canvas, w, h, hour24, minute, meta, primary, subtle, scale);
                break;
            case "nothing_transit":
                drawNothingTransit(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, centered);
                break;

            case "hyper_magazine":
                drawStretched(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, 0.56f, 1.82f * stretch, centered, 78f);
                break;
            case "hyper_rhombus":
            case "stacked":
                drawStacked(canvas, w, h, hh, mm, meta, primary, subtle, scale, stretch, centered, "sans-serif", true);
                break;
            case "hyper_classic":
                drawHyperClassicSplit(canvas, w, h, hh, mm, cal.getTime(), primary, subtle, scale, centered);
                break;

            case "ios_serif":
                drawHorizontal(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, stretch, centered,
                        tfSerif(), 70f, -0.02f, false);
                break;
            case "ios_glass":
                drawIosGlassOutline(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, stretch, centered);
                break;
            case "ios_bold":
            default:
                drawHorizontal(canvas, w, h, hh + ":" + mm, meta, primary, subtle, scale, stretch, centered,
                        tfBold(), 74f, -0.04f, false);
                break;
        }

        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        canvas.restore();
    }

    private void drawHorizontal(Canvas canvas, float w, float h, String time, String meta,
                                int primary, int subtle, float scale, float stretch,
                                boolean centered, Typeface tf, float sizeSp, float tracking, boolean dateBelow) {
        float x = centered ? w / 2f : dp(28);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        setReadableShadow(paint);

        if (!meta.isEmpty() && !dateBelow) {
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(14.5f) * scale);
            paint.setLetterSpacing(0.02f);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.27f, paint);
        }

        canvas.save();
        float cy = h * (meta.isEmpty() ? 0.66f : (dateBelow ? 0.60f : 0.78f));
        canvas.translate(x, cy);
        canvas.scale(1f, stretch);
        paint.setTypeface(tf);
        paint.setTextSize(sp(sizeSp) * scale);
        paint.setLetterSpacing(tracking);
        paint.setColor(primary);
        canvas.drawText(time, 0f, 0f, paint);
        canvas.restore();

        if (!meta.isEmpty() && dateBelow) {
            paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            paint.setTextSize(sp(12.5f) * scale);
            paint.setLetterSpacing(0.09f);
            paint.setColor(subtle);
            canvas.drawText(meta.toUpperCase(new Locale("ru", "RU")), x, h * 0.85f, paint);
        }
    }

    private void drawStretched(Canvas canvas, float w, float h, String time, String meta,
                               int primary, int subtle, float scale, float sx, float sy,
                               boolean centered, float sizeSp) {
        float x = centered ? w / 2f : dp(28);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        setReadableShadow(paint);

        if (!meta.isEmpty()) {
            paint.setTypeface(tfRegular());
            paint.setTextSize(sp(13.5f) * scale);
            paint.setLetterSpacing(0.06f);
            paint.setColor(subtle);
            canvas.drawText(meta.toUpperCase(new Locale("ru", "RU")), x, h * 0.16f, paint);
        }

        canvas.save();
        canvas.translate(x, h * (meta.isEmpty() ? 0.78f : 0.86f));
        canvas.scale(sx, sy);
        paint.setTypeface(tfBold());
        paint.setTextSize(sp(sizeSp) * scale);
        paint.setLetterSpacing(-0.02f);
        paint.setColor(primary);
        canvas.drawText(time, 0f, 0f, paint);
        canvas.restore();
    }

    private void drawStacked(Canvas canvas, float w, float h, String hh, String mm, String meta,
                             int primary, int subtle, float scale, float stretch,
                             boolean centered, String font, boolean boldTop) {
        float x = centered ? w / 2f : dp(28);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        paint.setTypeface(boldTop ? tfBold() : tfRegular());
        paint.setTextSize(sp(78f) * scale);
        paint.setLetterSpacing(-0.03f);
        setReadableShadow(paint);

        canvas.save();
        canvas.translate(x, h * 0.42f);
        canvas.scale(1f, Math.min(1.3f, stretch));
        paint.setColor(subtle);
        canvas.drawText(hh, 0f, 0f, paint);
        canvas.restore();

        canvas.save();
        canvas.translate(x, h * 0.80f);
        canvas.scale(1f, Math.min(1.3f, stretch));
        paint.setColor(primary);
        canvas.drawText(mm, 0f, 0f, paint);
        canvas.restore();

        if (!meta.isEmpty()) {
            paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            paint.setTextSize(sp(13f) * scale);
            paint.setLetterSpacing(0.05f);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.94f, paint);
        }
    }

    private void drawPixelOverlap(Canvas canvas, float w, float h, String hh, String mm, String meta,
                                  int primary, int subtle, float scale, float stretch, boolean centered) {
        float x = centered ? w / 2f : dp(34);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        paint.setTypeface(tfBold());
        paint.setTextSize(sp(92f) * scale);
        paint.setLetterSpacing(-0.06f);
        setReadableShadow(paint);

        paint.setColor(Color.argb(190, Color.red(subtle), Color.green(subtle), Color.blue(subtle)));
        canvas.drawText(hh, x - dp(10) * scale, h * 0.45f, paint);

        paint.setColor(primary);
        canvas.drawText(mm, x + dp(10) * scale, h * 0.78f, paint);

        if (!meta.isEmpty()) {
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(13f) * scale);
            paint.setLetterSpacing(0.04f);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.93f, paint);
        }
    }

    private void drawPixelInflate(Canvas canvas, float w, float h, String hh, String mm, String meta,
                                  int primary, int subtle, float scale, float stretch, boolean centered) {
        float x = centered ? w / 2f : dp(28);
        String text = hh + ":" + mm;
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        paint.setTypeface(tfBold());
        paint.setTextSize(sp(70f) * scale);
        paint.setLetterSpacing(-0.03f);
        setReadableShadow(paint);

        float cy = h * (meta.isEmpty() ? 0.67f : 0.76f);
        canvas.save();
        canvas.translate(x, cy);
        canvas.scale(1.06f, 0.96f * stretch);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(dp(7f) * scale);
        paint.setColor(primary);
        canvas.drawText(text, 0f, 0f, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(primary);
        canvas.drawText(text, 0f, 0f, paint);
        canvas.restore();

        if (!meta.isEmpty()) {
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(14f) * scale);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.27f, paint);
        }
    }

    private void drawOnePlusRed(Canvas canvas, float w, float h, String hh, String mm, String meta,
                                int opRed, int subtle, float scale, float stretch, boolean centered) {
        float x = centered ? w / 2f : dp(28);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(tfRegular());
        paint.setTextSize(sp(72f) * scale);
        paint.setLetterSpacing(-0.03f);
        setReadableShadow(paint);

        String rest = hh + ":" + mm;
        float totalW = paint.measureText(rest);
        float startX = centered ? (w - totalW) / 2f : x;
        float cy = h * (meta.isEmpty() ? 0.66f : 0.77f);

        if (!meta.isEmpty()) {
            paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
            paint.setTextSize(sp(14.5f) * scale);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.27f, paint);
            paint.setTextSize(sp(72f) * scale);
        }

        paint.setTextAlign(Paint.Align.LEFT);
        float cursor = startX;
        canvas.save();
        canvas.translate(0f, cy);
        canvas.scale(1f, stretch);
        for (int i = 0; i < rest.length(); i++) {
            char ch = rest.charAt(i);
            String s = String.valueOf(ch);
            paint.setColor((ch == '1' || i == 0) && hh.contains("1") ? (ch == '1' ? opRed : subtle) : (i < 2 ? opRed : subtle));
            canvas.drawText(s, cursor, 0f, paint);
            cursor += paint.measureText(s);
        }
        canvas.restore();
    }

    private void drawOnePlusEditorial(Canvas canvas, float w, float h, String hh, String mm, Date now,
                                      int primary, int subtle, float scale, float stretch, boolean centered) {
        float centerX = centered ? w / 2f : dp(64);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        setReadableShadow(paint);

        canvas.save();
        canvas.translate(centerX + dp(10) * scale, h * 0.80f);
        canvas.scale(0.68f, 1.48f * stretch);
        paint.setTypeface(tfLight());
        paint.setTextSize(sp(82f) * scale);
        paint.setColor(primary);
        canvas.drawText(hh + ":" + mm, 0f, 0f, paint);
        canvas.restore();

        if (!miniMode && config.showDate) {
            SimpleDateFormat fmt = new SimpleDateFormat("EEE  d MMM", new Locale("ru", "RU"));
            String vDate = fmt.format(now).toUpperCase(new Locale("ru", "RU"));
            canvas.save();
            canvas.translate(centerX - dp(92) * scale, h * 0.54f);
            canvas.rotate(-90f);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(11.5f) * scale);
            paint.setLetterSpacing(0.14f);
            paint.setColor(subtle);
            canvas.drawText(vDate, 0f, 0f, paint);
            canvas.restore();
        }
    }

    private void drawNothingDot(Canvas canvas, float w, float h, String hh, String mm, String meta,
                                int primary, int subtle, float scale, boolean centered) {
        float cell = dp(6.0f) * scale;
        float dotR = cell * 0.37f;
        float digitW = 5 * cell;
        float colonW = 2 * cell;
        float gap = cell * 1.4f;
        float totalW = digitW * 4 + colonW + gap * 4;

        float startX = centered ? (w - totalW) / 2f : dp(28);
        float startY = h * (meta.isEmpty() ? 0.32f : 0.22f);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(primary);
        setReadableShadow(paint);

        float cx = startX;
        drawMatrixGlyph(canvas, DIGITS_5X7[hh.charAt(0) - '0'], cx, startY, cell, dotR);
        cx += digitW + gap;
        drawMatrixGlyph(canvas, DIGITS_5X7[hh.charAt(1) - '0'], cx, startY, cell, dotR);
        cx += digitW + gap;
        drawMatrixGlyph(canvas, COLON_2X7, cx, startY, cell, dotR);
        cx += colonW + gap;
        drawMatrixGlyph(canvas, DIGITS_5X7[mm.charAt(0) - '0'], cx, startY, cell, dotR);
        cx += digitW + gap;
        drawMatrixGlyph(canvas, DIGITS_5X7[mm.charAt(1) - '0'], cx, startY, cell, dotR);

        if (!meta.isEmpty()) {
            paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(13.5f) * scale);
            paint.setLetterSpacing(0.06f);
            paint.setColor(subtle);
            canvas.drawText(meta, centered ? w / 2f : dp(28), startY + 7 * cell + dp(24) * scale, paint);
        }
    }

    private void drawNothingAnalog(Canvas canvas, float w, float h, int hour24, int minute,
                                   String meta, int primary, int subtle, float scale) {
        float cx = w / 2f;
        float cy = h * (meta.isEmpty() ? 0.50f : 0.44f);
        float r = Math.min(w, h) * (meta.isEmpty() ? 0.40f : 0.36f);

        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, dp(1.8f) * scale));
        paint.setColor(Color.argb(120, 255, 255, 255));
        canvas.drawCircle(cx, cy, r, paint);

        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 12; i++) {
            double rad = Math.toRadians(i * 30.0);
            boolean major = i % 3 == 0;
            float inner = r * (major ? 0.80f : 0.88f);
            float outer = r * 0.94f;
            paint.setStrokeWidth((major ? dp(2.4f) : dp(1.2f)) * scale);
            paint.setColor(major ? subtle : Color.argb(110, 255, 255, 255));
            canvas.drawLine(
                    cx + (float) Math.cos(rad) * inner, cy + (float) Math.sin(rad) * inner,
                    cx + (float) Math.cos(rad) * outer, cy + (float) Math.sin(rad) * outer,
                    paint
            );
        }

        // Hour hand
        double hRad = Math.toRadians(((hour24 % 12) + minute / 60.0) * 30.0 - 90.0);
        paint.setStrokeWidth(dp(4.2f) * scale);
        paint.setColor(subtle);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(hRad) * r * 0.50f, cy + (float) Math.sin(hRad) * r * 0.50f, paint);

        // Minute hand
        double mRad = Math.toRadians(minute * 6.0 - 90.0);
        paint.setStrokeWidth(dp(3.0f) * scale);
        paint.setColor(primary);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(mRad) * r * 0.72f, cy + (float) Math.sin(mRad) * r * 0.72f, paint);

        // Center dot
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(primary);
        canvas.drawCircle(cx, cy, dp(4.5f) * scale, paint);

        if (!meta.isEmpty()) {
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(13f) * scale);
            paint.setLetterSpacing(0.06f);
            paint.setColor(subtle);
            canvas.drawText(meta, cx, h * 0.92f, paint);
        }
    }

    private void drawNothingTransit(Canvas canvas, float w, float h, String time, String meta,
                                    int primary, int subtle, float scale, boolean centered) {
        float cx = centered ? w / 2f : dp(96);
        float cy = h * (meta.isEmpty() ? 0.50f : 0.45f);
        float r = dp(48f) * scale;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(4.5f) * scale);
        paint.setColor(primary);
        canvas.drawCircle(cx, cy, r, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(200, 0, 0, 0));
        float barH = dp(38f) * scale;
        float barW = dp(138f) * scale;
        canvas.drawRoundRect(cx - barW / 2f, cy - barH / 2f, cx + barW / 2f, cy + barH / 2f, dp(6), dp(6), paint);

        paint.setColor(subtle);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(tfBold());
        paint.setTextSize(sp(31f) * scale);
        canvas.drawText(time, cx, cy + dp(11f) * scale, paint);

        if (!meta.isEmpty()) {
            paint.setTextSize(sp(12.5f) * scale);
            paint.setLetterSpacing(0.08f);
            paint.setColor(subtle);
            canvas.drawText(meta.toUpperCase(new Locale("ru", "RU")), cx, h * 0.90f, paint);
        }
    }

    private void drawHyperClassicSplit(Canvas canvas, float w, float h, String hh, String mm, Date now,
                                       int primary, int subtle, float scale, boolean centered) {
        float anchorX = centered ? w * 0.48f : dp(126);
        float cy = h * 0.58f;
        setReadableShadow(paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.RIGHT);
        paint.setTypeface(tfRegular());
        paint.setTextSize(sp(60f) * scale);
        paint.setColor(primary);
        canvas.drawText(hh + ":" + mm, anchorX - dp(12) * scale, cy + dp(18) * scale, paint);

        // Vertical hairline divider
        paint.setColor(subtle);
        canvas.drawRect(anchorX, cy - dp(26) * scale, anchorX + dp(1.5f), cy + dp(24) * scale, paint);

        // Date stacked right of divider
        if (!miniMode) {
            SimpleDateFormat dayFmt = new SimpleDateFormat("d MMM", new Locale("ru", "RU"));
            SimpleDateFormat wkFmt = new SimpleDateFormat("EEEE", new Locale("ru", "RU"));
            String wk = wkFmt.format(now);
            if (!wk.isEmpty()) wk = Character.toUpperCase(wk.charAt(0)) + wk.substring(1);

            paint.setTextAlign(Paint.Align.LEFT);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(15f) * scale);
            paint.setColor(subtle);
            canvas.drawText(dayFmt.format(now).toUpperCase(new Locale("ru", "RU")), anchorX + dp(12) * scale, cy - dp(3) * scale, paint);
            paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            paint.setTextSize(sp(13f) * scale);
            canvas.drawText(wk, anchorX + dp(12) * scale, cy + dp(16) * scale, paint);
        }
    }

    private void drawIosGlassOutline(Canvas canvas, float w, float h, String time, String meta,
                                     int primary, int subtle, float scale, float stretch, boolean centered) {
        float x = centered ? w / 2f : dp(28);
        paint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        setReadableShadow(paint);

        if (!meta.isEmpty()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextSize(sp(14.5f) * scale);
            paint.setColor(subtle);
            canvas.drawText(meta, x, h * 0.27f, paint);
        }

        canvas.save();
        canvas.translate(x, h * (meta.isEmpty() ? 0.67f : 0.78f));
        canvas.scale(1f, stretch);
        paint.setTypeface(tfBold());
        paint.setTextSize(sp(74f) * scale);
        paint.setLetterSpacing(-0.02f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.8f, dp(2.2f) * scale));
        paint.setColor(primary);
        canvas.drawText(time, 0f, 0f, paint);
        canvas.restore();
    }

    private void drawMatrixGlyph(Canvas canvas, String[] rows, float x, float y, float cell, float radius) {
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                if (row.charAt(c) == '1') {
                    canvas.drawCircle(x + c * cell + cell * 0.5f, y + r * cell + cell * 0.5f, radius, paint);
                }
            }
        }
    }

    private void setReadableShadow(Paint p) {
        if (darkAmount > 0.6f || miniMode) {
            p.clearShadowLayer();
        } else {
            p.setShadowLayer(dp(6), 0f, dp(1.5f), Color.argb(Math.round(95 * (1f - darkAmount)), 0, 0, 0));
        }
    }

    private String buildMetaLine(Date now) {
        StringBuilder sb = new StringBuilder();
        if (config.showDate) {
            SimpleDateFormat fmt = new SimpleDateFormat("EEE, d MMMM", new Locale("ru", "RU"));
            String s = fmt.format(now);
            if (!s.isEmpty()) {
                sb.append(Character.toUpperCase(s.charAt(0))).append(s.substring(1));
            }
        }
        if (config.showBattery) {
            int bat = readBatteryPct();
            if (bat >= 0) {
                if (sb.length() > 0) sb.append("  •  ");
                sb.append(bat).append("%");
            }
        }
        if (config.customTag != null && !config.customTag.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(config.customTag.trim());
        }
        return sb.toString();
    }

    private int readBatteryPct() {
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent i = getContext().registerReceiver(null, filter);
            if (i != null) {
                int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    return Math.round((level * 100f) / scale);
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private static int blendToWhite(int color, float factor, int alpha) {
        int r = Math.round(Color.red(color) + (255 - Color.red(color)) * factor);
        int g = Math.round(Color.green(color) + (255 - Color.green(color)) * factor);
        int b = Math.round(Color.blue(color) + (255 - Color.blue(color)) * factor);
        return Color.argb(alpha, r, g, b);
    }

    private static float clampScale(int pct) {
        return Math.max(0.70f, Math.min(1.40f, pct / 100f));
    }

    private static float clampStretch(int pct) {
        return Math.max(0.75f, Math.min(1.60f, pct / 100f));
    }

    private Typeface tfRegular() {
        return FontLoader.get(getContext(), FontLoader.REGULAR, config.useBundledFont,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    private Typeface tfBold() {
        return FontLoader.get(getContext(), FontLoader.BOLD, config.useBundledFont,
                Typeface.create("sans-serif", Typeface.BOLD));
    }

    private Typeface tfLight() {
        return FontLoader.get(getContext(), FontLoader.LIGHT, config.useBundledFont,
                Typeface.create("sans-serif-thin", Typeface.NORMAL));
    }

    private Typeface tfSerif() {
        return FontLoader.get(getContext(), FontLoader.SERIF, config.useBundledFont,
                Typeface.create("serif", Typeface.BOLD));
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
