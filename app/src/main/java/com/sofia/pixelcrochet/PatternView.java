package com.sofia.pixelcrochet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class PatternView extends View {
    private int[][] labels = new int[0][0];
    private int[] colors = new int[0];
    private final Paint paint = new Paint();

    PatternView(Context context, JSONObject result) throws JSONException {
        super(context);
        JSONArray rows = result.getJSONArray("labels"); labels = new int[rows.length()][];
        for (int y = 0; y < rows.length(); y++) {
            JSONArray row = rows.getJSONArray(y); labels[y] = new int[row.length()];
            for (int x = 0; x < row.length(); x++) labels[y][x] = row.getInt(x);
        }
        JSONArray palette = result.getJSONArray("palette"); colors = new int[palette.length()];
        for (int i = 0; i < palette.length(); i++) colors[i] = Ui.color(palette.getJSONObject(i).getString("hex"));
        setMinimumHeight(Ui.dp(context, 260));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float ratio = labels.length > 0 && labels[0].length > 0 ? labels.length / (float) labels[0].length : 1f;
        setMeasuredDimension(width, Math.max(Ui.dp(getContext(), 220), Math.round(width * ratio)));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.surface(getContext()));
        if (labels.length == 0 || labels[0].length == 0) return;
        float cellW = getWidth() / (float) labels[0].length, cellH = getHeight() / (float) labels.length;
        for (int y = 0; y < labels.length; y++) for (int x = 0; x < labels[y].length; x++) {
            int index = labels[y][x] - 1;
            paint.setColor(index >= 0 && index < colors.length ? colors[index] : Color.MAGENTA);
            canvas.drawRect(x * cellW, y * cellH, (x + 1) * cellW + 0.4f, (y + 1) * cellH + 0.4f, paint);
        }
        if (Math.max(labels.length, labels[0].length) <= 60) {
            paint.setColor(0x38FFFFFF); paint.setStrokeWidth(1);
            for (int x = 1; x < labels[0].length; x++) canvas.drawLine(x * cellW, 0, x * cellW, getHeight(), paint);
            for (int y = 1; y < labels.length; y++) canvas.drawLine(0, y * cellH, getWidth(), y * cellH, paint);
        }
    }
}
