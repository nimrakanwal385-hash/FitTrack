package pk.edu.uni.fitttrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

public class GaugeView extends View {

    private static final int[] COLORS = {0xFF22C55E, 0xFFFACC15, 0xFFF97316, 0xFFEF4444};

    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float bmi = 0f;

    public GaugeView(Context c) {
        super(c);
        init();
    }

    public GaugeView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    public GaugeView(Context c, AttributeSet a, int defStyleAttr) {
        super(c, a, defStyleAttr);
        init();
    }

    private void init() {
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.BUTT);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setColor(0xFF111827);
    }

    public void setBmi(float value) {
        bmi = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float stroke = Math.min(w, h * 2) * 0.1f;
        float radius = Math.min((w - stroke) / 2f, h - stroke - 8f);
        if (radius <= 0) return;

        float cx = w / 2f;
        float cy = stroke / 2f + radius;

        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
        arc.setStrokeWidth(stroke);
        for (int i = 0; i < 4; i++) {
            arc.setColor(COLORS[i]);
            canvas.drawArc(oval, 180 + i * 45, 45, false, arc);
        }

        // marker (BMI 10..40 maps to the half circle)
        float t = Math.max(0f, Math.min(1f, (bmi - 10f) / 30f));
        double ang = Math.toRadians(180 + t * 180);
        float mx = (float) (cx + radius * Math.cos(ang));
        float my = (float) (cy + radius * Math.sin(ang));
        dot.setColor(0xFF111827);
        canvas.drawCircle(mx, my, stroke * 0.62f, dot);
        dot.setColor(0xFFFFFFFF);
        canvas.drawCircle(mx, my, stroke * 0.45f, dot);

        // texts
        float titleSize = radius * 0.2f;
        float bmiSize = radius * 0.42f;
        if (titleSize > 0) text.setTextSize(titleSize);
        canvas.drawText("BMI", cx, cy - radius * 0.52f, text);
        if (bmiSize > 0) text.setTextSize(bmiSize);
        canvas.drawText(String.format(Locale.US, "%.1f", bmi), cx, cy - radius * 0.1f, text);
    }
}

