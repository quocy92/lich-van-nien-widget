package com.vn.amlichwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.util.Calendar;

public class SummaryWidgetProvider extends AppWidgetProvider {

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SummaryWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        Calendar cal = Calendar.getInstance();
        int dd = cal.get(Calendar.DAY_OF_MONTH);
        int mm = cal.get(Calendar.MONTH) + 1;
        int yy = cal.get(Calendar.YEAR);
        LunarCalendarHelper.LunarDate lunar = LunarCalendarHelper.getTodayLunar();

        SharedPreferences prefs = context.getSharedPreferences("WidgetData", Context.MODE_PRIVATE);
        String weather = prefs.getString("weather_short", "25°C");
        String quote = prefs.getString("daily_quote", "“Tâm an vạn sự an.”");

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_summary);
        views.setTextViewText(R.id.s_solar, String.format("%s, %02d/%02d/%d", lunar.weekday, dd, mm, yy));
        views.setTextViewText(R.id.s_lunar, String.format("Âm: %02d/%02d %s", lunar.day, lunar.month, lunar.canChiYear));
        views.setTextViewText(R.id.s_weather, weather);
        views.setTextViewText(R.id.s_quote, quote);

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.summary_root, pendingIntent);

        manager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }
}
