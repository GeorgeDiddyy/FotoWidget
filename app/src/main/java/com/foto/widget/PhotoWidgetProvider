package com.foto.widget;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;
import java.io.File;

public class PhotoWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        File[] files = MainActivity.getPhotosDir(context).listFiles();
        boolean hasPhotos = files != null && files.length > 0;

        for (int appWidgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

            Intent svcIntent = new Intent(context, PhotoWidgetService.class);
            svcIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            svcIntent.setData(Uri.parse(svcIntent.toUri(Intent.URI_INTENT_SCHEME)));
            views.setRemoteAdapter(R.id.widget_flipper, svcIntent);

            views.setViewVisibility(R.id.widget_empty, hasPhotos ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.widget_flipper, hasPhotos ? View.VISIBLE : View.GONE);

            Intent openApp = new Intent(context, MainActivity.class);
            PendingIntent piApp = PendingIntent.getActivity(context, 0, openApp, PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_empty, piApp);

            Intent fullIntent = new Intent(context, FullscreenActivity.class);
            PendingIntent piFull = PendingIntent.getActivity(context, 1, fullIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
            views.setPendingIntentTemplate(R.id.widget_flipper, piFull);

            appWidgetManager.updateAppWidget(appWidgetId, views);
            appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_flipper);
        }
    }
}
