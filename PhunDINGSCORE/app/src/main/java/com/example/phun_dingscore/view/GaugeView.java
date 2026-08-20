package com.example.phun_dingscore.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

public class GaugeView extends View {
    private static final int COLOR_TRACK = Color.parseColor("#e7eaf5");
    private static final int COLOR_GREEN = Color.parseColor("#5fa876");
    private static final int COLOR_AMBER = Color.parseColor("#e0a13a");
    private static final int COLOR_RED = Color.parseColor("#d1594b");
    private static final int COLOR_GREY = Color.parseColor("#9ca3af");
    private static final int COLOR_NEEDLE = Color.parseColor("#111827");

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint needlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();

    private boolean neutral = true;
    private double needleValue = 50;
    private double zoneSplit1 = 50;
    private double zoneSplit2 = 80;
    private boolean finalMode = false;
    private double finalPassMarkPercent = 50;

    public GaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        needlePaint.setStyle(Paint.Style.STROKE);
        needlePaint.setStrokeCap(Paint.Cap.ROUND);
        hubPaint.setStyle(Paint.Style.FILL);
    }

    public void setNeutral() {
        neutral = true;
        finalMode = false;
        needleValue = 50;
        invalidate();
    }
    public void setRequiredMode(double requiredOnRemaining) {
        neutral = false;
        finalMode = false;
        needleValue = Math.max(0, Math.min(100, requiredOnRemaining));
        zoneSplit1 = 50;
        zoneSplit2 = 80;
        invalidate();
    }

    public void setFinalMode(double finalMark, double passMark) {
        neutral = false;
        finalMode = true;
        needleValue = Math.max(0, Math.min(100, finalMark));
        finalPassMarkPercent = Math.max(0, Math.min(100, passMark));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float strokeWidth = w * 0.09f;
        float radius = Math.min(w / 2f - strokeWidth, h - strokeWidth);
        if (radius <= 0 ) return;

        float cx = w /2f;
        float cy = h - strokeWidth / 2f;

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        arcPaint.setStrokeWidth(strokeWidth);
        arcPaint.setColor(COLOR_TRACK);
        canvas.drawArc(arcRect, 180, 180, false, arcPaint);

        if (!neutral) {
            if (finalMode) {
                float splitSweep = (float) (finalPassMarkPercent / 100.0 * 180.0);
                arcPaint.setColor(COLOR_RED);
                canvas.drawArc(arcRect, 180, splitSweep, false, arcPaint);
                arcPaint.setColor(COLOR_GREEN);
                canvas.drawArc(arcRect, 180 + splitSweep, 180 - splitSweep,false, arcPaint);
            } else {
                float sweep1 = (float) (zoneSplit1 / 100.0 * 180.0);
                float sweep2 = (float) (zoneSplit2 / 100.0 * 180.0);
                arcPaint.setColor(COLOR_GREEN);
                canvas.drawArc(arcRect, 180, sweep1, false, arcPaint);
                arcPaint.setColor(COLOR_AMBER);
                canvas.drawArc(arcRect, 180 + sweep1, sweep2 - sweep1, false, arcPaint);
                arcPaint.setColor(COLOR_RED);
                canvas.drawArc(arcRect, 180 + sweep2, 180 - sweep2, false, arcPaint);
            }
        }

        double angleDeg = 180 - (needleValue / 100.0 * 180.0);
        double angleRad = Math.toRadians(angleDeg);
        float needleLength = radius - strokeWidth * 0.9f;
        float tipX = (float) (cx + needleLength * Math.cos(angleRad));
        float tipY = (float) (cy - needleLength * Math.sin(angleRad));

        needlePaint.setStrokeWidth(w * 0.02f);
        needlePaint.setColor(neutral ? COLOR_GREY : COLOR_NEEDLE);
        canvas.drawLine(cx, cy, tipX, tipY, needlePaint);

        hubPaint.setColor(neutral ? COLOR_GREY : COLOR_NEEDLE);
        canvas.drawCircle(cx, cy, w * 0.035f, hubPaint);
    }
}
