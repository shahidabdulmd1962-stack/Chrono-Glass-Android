package com.hasib.chronoglass;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

public class ClockWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_TICK =
            "com.hasib.chronoglass.CLOCK_TICK";

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        scheduleClock(context);
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids) {

        scheduleClock(context);
        updateAll(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);

        String action = intent.getAction();

        if (ACTION_TICK.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)) {

            updateAll(context);
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context,
            AppWidgetManager manager,
            int widgetId,
            Bundle options) {

        super.onAppWidgetOptionsChanged(
                context, manager, widgetId, options);

        updateWidget(context, manager, widgetId);
    }

    public static void updateAll(Context context) {

        AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

        ComponentName component =
                new ComponentName(
                        context,
                        ClockWidgetProvider.class);

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    public static void updateWidget(
            Context context,
            AppWidgetManager manager,
            int widgetId) {

        Bundle options = manager.getAppWidgetOptions(widgetId);

        int width = options.getInt(
                AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220);

        int height = options.getInt(
                AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120);

        width = Math.max(80, width);
        height = Math.max(60, height);

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_clock);

        views.setImageViewBitmap(
                R.id.clock_image,
                ClockRenderer.render(context, width, height));

        Intent openIntent = new Intent(context, MainActivity.class);

        PendingIntent pending = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);

        views.setOnClickPendingIntent(
                R.id.clock_image, pending);

        manager.updateAppWidget(widgetId, views);
    }

    public static void scheduleClock(Context context) {

        AlarmManager alarm =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        Intent intent = new Intent(
                context, ClockWidgetProvider.class);

        intent.setAction(ACTION_TICK);

        PendingIntent pending = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);

        long interval = 60 * 1000L;

        alarm.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + interval,
                interval,
                pending);
    }

    public static void cancelClock(Context context) {

        Intent intent = new Intent(
                context, ClockWidgetProvider.class);

        intent.setAction(ACTION_TICK);

        PendingIntent pending = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarm =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        alarm.cancel(pending);
    }

    @Override
    public void onDisabled(Context context) {
        cancelClock(context);
        super.onDisabled(context);
    }
}
