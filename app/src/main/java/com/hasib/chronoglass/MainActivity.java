package com.hasib.chronoglass;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;

public class MainActivity extends Activity {

    private android.content.SharedPreferences prefs;

    private final int BG = Color.rgb(14, 23, 38);
    private final int FG = Color.rgb(240, 243, 248);
    private final int MUTED = Color.rgb(160, 174, 195);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
                "chrono_settings", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(24);
        root.setPadding(padding, dp(35), padding, padding);
        root.setBackgroundColor(BG);

        TextView title = new TextView(this);
        title.setText("Chrono Glass");
        title.setTextSize(28);
        title.setTextColor(FG);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Minimal Clock Widget");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        root.addView(subtitle);

        addSpace(root, 35);
        addSection(root, "CLOCK SETTINGS");

        addSwitch(root,
                "24-hour format",
                "Display time in 24-hour format",
                "24_hour", true);

        addSwitch(root,
                "Show date",
                "Display date above the clock",
                "show_date", true);

        addSpace(root, 25);
        addSection(root, "APPEARANCE");

        addSwitch(root,
                "Maximize text",
                "Use the largest possible clock size",
                "max_text", true);

        addSpace(root, 25);
        addSection(root, "WIDGET FEATURES");

        TextView features = new TextView(this);
        features.setText(
                "• Transparent background\n\n" +
                "• Liquid glass typography\n\n" +
                "• Horizontal and vertical resizing\n\n" +
                "• Automatic text scaling\n\n" +
                "• Dynamic clock updates");

        features.setTextColor(FG);
        features.setTextSize(15);
        features.setLineSpacing(dp(5), 1f);
        root.addView(features);

        addSpace(root, 30);
        addSection(root, "HOW TO ADD WIDGET");

        TextView guide = new TextView(this);
        guide.setText(
                "1. Long press your Home Screen.\n\n" +
                "2. Open Widgets.\n\n" +
                "3. Find Chrono Glass.\n\n" +
                "4. Drag it onto your Home Screen.\n\n" +
                "5. Resize it using the widget handles.");

        guide.setTextColor(MUTED);
        guide.setTextSize(14);
        root.addView(guide);

        setContentView(root);
    }

    private void addSection(
            LinearLayout root,
            String text) {

        TextView section = new TextView(this);
        section.setText(text);
        section.setTextSize(12);
        section.setTextColor(MUTED);
        section.setTypeface(null, Typeface.BOLD);
        root.addView(section);
    }

    private void addSwitch(
            LinearLayout root,
            String label,
            String description,
            String key,
            boolean defaultValue) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(0, dp(18), 0, dp(10));

        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextColor(FG);
        toggle.setTextSize(16);
        toggle.setChecked(
                prefs.getBoolean(key, defaultValue));

        TextView detail = new TextView(this);
        detail.setText(description);
        detail.setTextColor(MUTED);
        detail.setTextSize(12);

        item.addView(toggle);
        item.addView(detail);

        toggle.setOnCheckedChangeListener(
                (button, checked) -> {
                    prefs.edit()
                            .putBoolean(key, checked)
                            .apply();

                    ClockWidgetProvider.updateAll(this);
                });

        root.addView(item);
    }

    private void addSpace(
            LinearLayout root,
            int height) {

        android.view.View space =
                new android.view.View(this);

        root.addView(
                space,
                new LinearLayout.LayoutParams(-1, dp(height)));
    }

    private int dp(float value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density + 0.5f);
    }
}
