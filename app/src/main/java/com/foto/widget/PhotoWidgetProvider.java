package com.foto.widget;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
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
            views.setRemoteAdapter(R.id.widget_list, svcIntent);

            views.setViewVisibility(R.id.widget_empty, hasPhotos ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.widget_list, hasPhotos ? View.VISIBLE : View.GONE);

            Intent openApp = new Intent(context, MainActivity.class);
            PendingIntent piApp = PendingIntent.getActivity(context, appWidgetId, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_empty, piApp);

            Intent fullIntent = new Intent();
            fullIntent.setComponent(new ComponentName(context, FullscreenActivity.class));
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent piFull = PendingIntent.getActivity(context, appWidgetId + 1000, fullIntent, flags);
            views.setPendingIntentTemplate(R.id.widget_list, piFull);

            appWidgetManager.updateAppWidget(appWidgetId, views);
            appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_list);
        }
    }
}
