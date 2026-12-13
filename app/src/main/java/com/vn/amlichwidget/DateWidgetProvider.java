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

public class DateWidgetProvider extends AppWidgetProvider {

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, DateWidgetProvider.class));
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
        String eventText = prefs.getString("next_event", "Chạm để mở Lịch Vạn Niên & thêm sự kiện");

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_date);
        views.setTextViewText(R.id.w_weekday, lunar.weekday);
        views.setTextViewText(R.id.w_month_year, "Tháng " + mm + "/" + yy);
        views.setTextViewText(R.id.w_solar_day, String.valueOf(dd));
        views.setTextViewText(R.id.w_lunar_date, String.format("%02d/%02d%s Âm lịch", lunar.day, lunar.month, lunar.leap == 1 ? " (Nhuận)" : ""));
        views.setTextViewText(R.id.w_canchi, "Ngày " + lunar.canChiDay + " • Năm " + lunar.canChiYear);
        views.setTextViewText(R.id.w_event, eventText);

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        manager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }
}
