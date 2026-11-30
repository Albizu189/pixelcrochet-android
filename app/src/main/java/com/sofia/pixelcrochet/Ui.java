package com.sofia.pixelcrochet;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

final class Ui {
    static final int CORAL = Color.rgb(239, 128, 107);
    static final int TEAL = Color.rgb(38, 125, 120);
    private Ui() {}

    static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }
    static int background(Context context) { return dark(context) ? Color.rgb(33, 30, 30) : Color.rgb(255, 248, 240); }
    static int surface(Context context) { return dark(context) ? Color.rgb(47, 42, 42) : Color.WHITE; }
    static int ink(Context context) { return dark(context) ? Color.rgb(255, 245, 237) : Color.rgb(48, 43, 42); }
    static int muted(Context context) { return dark(context) ? Color.rgb(202, 188, 182) : Color.rgb(112, 96, 89); }
    static int border(Context context) { return dark(context) ? Color.rgb(78, 67, 64) : Color.rgb(240, 219, 204); }
    static int dp(Context context, float value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }

    static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context); layout.setOrientation(LinearLayout.VERTICAL); return layout;
    }
    static LinearLayout row(Context context) {
        LinearLayout layout = new LinearLayout(context); layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL); return layout;
    }
    static LinearLayout card(Context context) {
        LinearLayout card = column(context); int padding = dp(context, 18); card.setPadding(padding, padding, padding, padding);
        GradientDrawable background = new GradientDrawable(); background.setColor(surface(context));
        background.setCornerRadius(dp(context, 20)); background.setStroke(dp(context, 1), border(context));
        card.setBackground(background); margins(card, 0, 0, 0, 12); return card;
    }
    static TextView text(Context context, String value, float size, int color) {
        TextView view = new TextView(context); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        view.setLineSpacing(0, 1.12f); return view;
    }
    static TextView title(Context context, String value) {
        TextView view = text(context, value, 28, ink(context)); view.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return view;
    }
    static TextView heading(Context context, String value) {
        TextView view = text(context, value, 20, ink(context)); view.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return view;
    }
    static TextView body(Context context, String value) { return text(context, value, 16, muted(context)); }
    static TextView label(Context context, String value) {
        TextView view = text(context, value, 14, ink(context)); view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        margins(view, 0, 12, 0, 4); return view;
    }
    static AppCompatButton button(Context context, String value, boolean primary) {
        AppCompatButton button = new AppCompatButton(context); button.setText(value); button.setAllCaps(false);
        button.setTextSize(15); button.setMinHeight(dp(context, 48)); button.setGravity(Gravity.CENTER);
        button.setBackgroundTintList(ColorStateList.valueOf(primary ? CORAL : surface(context)));
        button.setTextColor(primary ? Color.WHITE : ink(context));
        if (!primary) {
            GradientDrawable background = new GradientDrawable(); background.setColor(surface(context));
            background.setCornerRadius(dp(context, 14)); background.setStroke(dp(context, 1), border(context));
            button.setBackground(background); button.setBackgroundTintList(null);
        }
        margins(button, 0, 6, 0, 4); return button;
    }
    static EditText input(Context context, String hint, String value, boolean number) {
        EditText input = new EditText(context); input.setHint(hint); input.setText(value); input.setTextSize(16);
        input.setTextColor(ink(context)); input.setHintTextColor(muted(context)); input.setSingleLine(true);
        input.setInputType(number ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        GradientDrawable background = new GradientDrawable(); background.setColor(background(context));
        background.setCornerRadius(dp(context, 12)); background.setStroke(dp(context, 1), border(context));
        input.setBackground(background); int p = dp(context, 12); input.setPadding(p, p, p, p); margins(input, 0, 3, 0, 8); return input;
    }
    static ImageView image(Context context, Bitmap bitmap) {
        ImageView image = new ImageView(context); image.setImageBitmap(bitmap); image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setAdjustViewBounds(true); image.setMinimumHeight(dp(context, 140));
        GradientDrawable background = new GradientDrawable(); background.setColor(border(context)); background.setCornerRadius(dp(context, 14));
        image.setBackground(background); image.setClipToOutline(true); margins(image, 0, 8, 0, 8); return image;
    }
    static ScrollView scroll(Context context, View content) {
        ScrollView scroll = new ScrollView(context); scroll.setFillViewport(true); scroll.addView(content); return scroll;
    }
    static View spacer(Context context, int height) {
        View view = new View(context); view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(context, height))); return view;
    }
    static void margins(View view, int left, int top, int right, int bottom) {
        Context c = view.getContext();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(c, left), dp(c, top), dp(c, right), dp(c, bottom)); view.setLayoutParams(params);
    }
    static LinearLayout.LayoutParams weighted(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }
    static String date(String iso) {
        if (iso == null || iso.isEmpty()) return "—";
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("UTC")); Date date = parser.parse(iso);
            return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(date);
        } catch (Exception ignored) { return iso; }
    }
    static int color(String hex) { try { return Color.parseColor(hex); } catch (Exception ignored) { return CORAL; } }
}
