package com.perefv.lockscreenwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.Toast;

public class LockWidgetProvider extends AppWidgetProvider {

    private static final String ACTION_LOCK = "com.perefv.lockscreenwidget.ACTION_LOCK";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        Intent intent = new Intent(context, LockWidgetProvider.class).setAction(ACTION_LOCK);
        PendingIntent pending = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int id : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_lock);
            views.setOnClickPendingIntent(R.id.lock_button, pending);
            manager.updateAppWidget(id, views);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_LOCK.equals(intent.getAction())) {
            if (!LockAccessibilityService.lockScreen()) {
                Toast.makeText(context, R.string.enable_service_toast, Toast.LENGTH_LONG).show();
            }
        }
    }
}
