package com.sofia.pixelcrochet;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

final class RoiView extends View {
    interface Listener { void changed(Models.Roi roi); }
    private final Bitmap bitmap;
    private final Models.Roi roi;
    private final Listener listener;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int mode = 0;
    private float lastX, lastY;

    RoiView(Context context, Bitmap bitmap, Models.Roi roi, Listener listener) {
        super(context); this.bitmap = bitmap; this.roi = roi; this.listener = listener;
        setMinimumHeight(Ui.dp(context, 260));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(width, Math.max(Ui.dp(getContext(), 240), width * 3 / 4));
    }

    private RectF rectangle() {
        return new RectF(roi.x * getWidth() / 400f, roi.y * getHeight() / 300f,
                (roi.x + roi.w) * getWidth() / 400f, (roi.y + roi.h) * getHeight() / 300f);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap != null) canvas.drawBitmap(bitmap, null, new RectF(0, 0, getWidth(), getHeight()), null);
        else { canvas.drawColor(Ui.border(getContext())); }
        RectF r = rectangle();
        paint.setColor(0x66000000); paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(0, 0, getWidth(), r.top, paint); canvas.drawRect(0, r.bottom, getWidth(), getHeight(), paint);
        canvas.drawRect(0, r.top, r.left, r.bottom, paint); canvas.drawRect(r.right, r.top, getWidth(), r.bottom, paint);
        paint.setColor(Ui.CORAL); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Ui.dp(getContext(), 3));
        canvas.drawRect(r, paint);
        paint.setStyle(Paint.Style.FILL); canvas.drawCircle(r.right, r.bottom, Ui.dp(getContext(), 11), paint);
        paint.setColor(Color.WHITE); canvas.drawCircle(r.right, r.bottom, Ui.dp(getContext(), 4), paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY(); RectF r = rectangle();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                if (Math.hypot(x - r.right, y - r.bottom) < Ui.dp(getContext(), 44)) mode = 2;
                else if (r.contains(x, y)) mode = 1;
                else { mode = 2; roi.x = (int) (x * 400 / getWidth()); roi.y = (int) (y * 300 / getHeight()); roi.w = 20; roi.h = 20; roi.clamp(); }
                lastX = x; lastY = y; return true;
            case MotionEvent.ACTION_MOVE:
                float dx = (x - lastX) * 400 / getWidth(), dy = (y - lastY) * 300 / getHeight();
                if (mode == 1) {
                    roi.x = Math.max(0, Math.min(400 - roi.w, roi.x + Math.round(dx)));
                    roi.y = Math.max(0, Math.min(300 - roi.h, roi.y + Math.round(dy)));
                } else if (mode == 2) { roi.w += Math.round(dx); roi.h += Math.round(dy); }
                roi.clamp(); lastX = x; lastY = y; invalidate();
                if (listener != null) listener.changed(roi); return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mode = 0; getParent().requestDisallowInterceptTouchEvent(false); return true;
        }
        return super.onTouchEvent(event);
    }
}
