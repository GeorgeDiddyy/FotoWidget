package com.foto.widget;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import java.io.File;
import java.util.*;

public class PhotoWidgetProvider extends AppWidgetProvider {
    public static final String ACT_PREV = "com.foto.widget.PREV";
    public static final String ACT_NEXT = "com.foto.widget.NEXT";

    private static Bitmap decodeSafe(String path, int maxDim) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        int sample = 1;
        while ((o.outWidth / sample) > maxDim || (o.outHeight / sample) > maxDim) {
            sample *= 2;
        }
        o.inJustDecodeBounds = false;
        o.inSampleSize = Math.max(1, sample);
        return BitmapFactory.decodeFile(path, o);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String act = intent.getAction();
        if (ACT_PREV.equals(act) || ACT_NEXT.equals(act)) {
            int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            SharedPreferences prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE);
            int idx = prefs.getInt("idx_" + appWidgetId, 0);
            idx = ACT_NEXT.equals(act) ? (idx + 1) : (idx - 1);
            prefs.edit().putInt("idx_" + appWidgetId, idx).apply();

            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID)
                ? new int[]{appWidgetId}
                : mgr.getAppWidgetIds(new ComponentName(context, PhotoWidgetProvider.class));
            onUpdate(context, mgr, ids);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        File[] raw = MainActivity.getPhotosDir(context).listFiles();
        List<File> photos = new ArrayList<>();
        if (raw != null) {
            Arrays.sort(raw, Comparator.comparingLong(File::lastModified));
            Collections.addAll(photos, raw);
        }

        SharedPreferences prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE);

        for (int appWidgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

            if (photos.isEmpty()) {
                views.setViewVisibility(R.id.widget_empty, View.VISIBLE);
                views.setViewVisibility(R.id.widget_image, View.GONE);
                views.setViewVisibility(R.id.widget_zones, View.GONE);
                views.setViewVisibility(R.id.widget_counter, View.GONE);

                Intent openApp = new Intent(context, MainActivity.class);
                PendingIntent piApp = PendingIntent.getActivity(context, appWidgetId, openApp,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(R.id.widget_empty, piApp);
            } else {
                int count = photos.size();
                int idx = prefs.getInt("idx_" + appWidgetId, 0);
                idx = ((idx % count) + count) % count;
                prefs.edit().putInt("idx_" + appWidgetId, idx).apply();

                Bitmap bmp = decodeSafe(photos.get(idx).getAbsolutePath(), 720);
                if (bmp != null) views.setImageViewBitmap(R.id.widget_image, bmp);

                views.setTextViewText(R.id.widget_counter, (idx + 1) + "/" + count);
                views.setViewVisibility(R.id.widget_empty, View.GONE);
                views.setViewVisibility(R.id.widget_image, View.VISIBLE);
                views.setViewVisibility(R.id.widget_zones, View.VISIBLE);
                views.setViewVisibility(R.id.widget_counter, View.VISIBLE);

                Intent prev = new Intent(context, PhotoWidgetProvider.class).setAction(ACT_PREV);
                prev.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                views.setOnClickPendingIntent(R.id.btn_prev, PendingIntent.getBroadcast(
                    context, appWidgetId * 10 + 1, prev, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

                Intent next = new Intent(context, PhotoWidgetProvider.class).setAction(ACT_NEXT);
                next.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                views.setOnClickPendingIntent(R.id.btn_next, PendingIntent.getBroadcast(
                    context, appWidgetId * 10 + 2, next, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

                Intent full = new Intent(context, FullscreenActivity.class);
                full.putExtra("start_idx", idx);
                full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                views.setOnClickPendingIntent(R.id.btn_fullscreen, PendingIntent.getActivity(
                    context, appWidgetId * 10 + 3, full, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            }

            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
