package com.hasib.chronoglass;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockRenderer {

    public static Bitmap render(
            Context context,
            int widthDp,
            int heightDp) {

        float density = context.getResources()
                .getDisplayMetrics().density;

        int width = Math.max(1, (int) (widthDp * density));
        int height = Math.max(1, (int) (heightDp * density));

        Bitmap bitmap = Bitmap.createBitmap(
                width, height, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.TRANSPARENT);

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "chrono_settings", Context.MODE_PRIVATE);

        boolean use24Hour = prefs.getBoolean("24_hour", true);
        boolean showDate = prefs.getBoolean("show_date", true);
        boolean maximize = prefs.getBoolean("max_text", true);

        Date now = new Date();

        String pattern = use24Hour ? "HH:mm" : "h:mm";

        String time = new SimpleDateFormat(
                pattern, Locale.ENGLISH).format(now);

        String date = new SimpleDateFormat(
                "EEE d MMM", Locale.ENGLISH).format(now);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setTypeface(Typeface.create(
                "sans-serif-thin", Typeface.NORMAL));

        paint.setTextSize(1f);

        float measuredWidth = paint.measureText(time);

        float availableWidth = width * 0.90f;

        float availableHeight = showDate
                ? height * 0.57f
                : height * 0.76f;

        float fontSize = Math.min(
                availableWidth / measuredWidth,
                availableHeight);

        if (!maximize) {
            fontSize *= 0.80f;
        }

        fontSize = Math.max(1f, fontSize);

        paint.setTextSize(fontSize);

        Paint.FontMetrics metrics = paint.getFontMetrics();

        float centerY = showDate
                ? height * 0.69f
                : height * 0.53f;

        float baseline = centerY -
                (metrics.ascent + metrics.descent) / 2f;

        float textWidth = paint.measureText(time);

        float startX = (width - textWidth) / 2f;

        if (showDate) {

            Paint datePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            datePaint.setTypeface(Typeface.create(
                    "sans-serif-medium", Typeface.NORMAL));

            datePaint.setTextAlign(Paint.Align.CENTER);

            float dateSize = Math.min(
                    fontSize * 0.23f,
                    height * 0.13f);

            datePaint.setTextSize(dateSize);

            datePaint.setColor(
                    Color.rgb(235, 239, 246));

            datePaint.setShadowLayer(
                    dateSize * 0.10f,
                    0,
                    1,
                    Color.argb(80, 0, 0, 0));

            canvas.drawText(
                    date,
                    width / 2f,
                    height * 0.18f + dateSize / 2f,
                    datePaint);
        }

        float x = startX;

        for (int i = 0; i < time.length(); i++) {

            String character =
                    String.valueOf(time.charAt(i));

            drawGlassText(
                    canvas,
                    character,
                    x,
                    baseline,
                    fontSize,
                    paint,
                    i < 2);

            x += paint.measureText(character);
        }

        return bitmap;
    }

    private static void drawGlassText(
            Canvas canvas,
            String text,
            float x,
            float y,
            float size,
            Paint paint,
            boolean darkGlass) {

        paint.setTextSize(size);

        int topColor;
        int bottomColor;

        if (darkGlass) {
            topColor = Color.rgb(205, 214, 229);
            bottomColor = Color.rgb(74, 88, 110);
        } else {
            topColor = Color.rgb(255, 255, 250);
            bottomColor = Color.rgb(178, 190, 208);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(Color.WHITE);

        paint.setShadowLayer(
                size * 0.09f,
                0,
                size * 0.035f,
                Color.argb(100, 0, 0, 0));

        canvas.drawText(text, x, y, paint);

        paint.clearShadowLayer();

        paint.setShader(new LinearGradient(
                x,
                y - size,
                x,
                y + size * 0.15f,
                topColor,
                bottomColor,
                Shader.TileMode.CLAMP));

        canvas.drawText(text, x, y, paint);

        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size * 0.012f);
        paint.setColor(Color.argb(110, 255, 255, 255));

        canvas.drawText(text, x, y, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(65, 255, 255, 255));

        canvas.drawText(
                text,
                x,
                y - size * 0.012f,
                paint);

        paint.setColor(Color.WHITE);
    }
}
