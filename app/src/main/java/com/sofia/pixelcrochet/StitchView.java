package com.sofia.pixelcrochet;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;

final class StitchView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase = 0;
    private final ValueAnimator animator = ValueAnimator.ofFloat(0, 1);

    StitchView(Context context) {
        super(context);
        animator.setDuration(1200); animator.setRepeatCount(ValueAnimator.INFINITE); animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> { phase = (float) animation.getAnimatedValue(); invalidate(); });
        setMinimumHeight(Ui.dp(context, 90));
    }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); animator.start(); }
    @Override protected void onDetachedFromWindow() { animator.cancel(); super.onDetachedFromWindow(); }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth() / 7f, getHeight() / 3f);
        float start = (getWidth() - size * 5) / 2;
        int[] palette = {Ui.CORAL, Ui.TEAL, Ui.CORAL};
        for (int i = 0; i < 3; i++) {
            float wave = (float) Math.sin((phase + i * .18) * Math.PI * 2);
            float top = getHeight() / 2f - size / 2 - wave * size * .35f;
            paint.setColor(palette[i]);
            canvas.drawRoundRect(new RectF(start + i * size * 2, top, start + i * size * 2 + size, top + size), size * .22f, size * .22f, paint);
        }
    }
}
