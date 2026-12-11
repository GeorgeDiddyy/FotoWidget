package com.foto.widget;

import android.content.*;
import android.graphics.*;
import android.widget.*;
import java.io.File;
import java.util.*;

public class PhotoWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new PhotoFactory(getApplicationContext());
    }

    static class PhotoFactory implements RemoteViewsFactory {
        private final Context ctx;
        private final List<File> photos = new ArrayList<>();

        PhotoFactory(Context ctx) { this.ctx = ctx; }

        @Override public void onCreate() {}

        @Override
        public void onDataSetChanged() {
            photos.clear();
            File[] files = MainActivity.getPhotosDir(ctx).listFiles();
            if (files != null) {
                Arrays.sort(files, Comparator.comparingLong(File::lastModified));
                Collections.addAll(photos, files);
            }
        }

        @Override public void onDestroy() { photos.clear(); }
        @Override public int getCount() { return photos.size(); }

        private Bitmap decodeSafe(String path, int maxDim) {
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
        public RemoteViews getViewAt(int position) {
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_item);
            if (position < 0 || position >= photos.size()) return rv;

            File f = photos.get(position);
            Bitmap bmp = decodeSafe(f.getAbsolutePath(), 700);
            if (bmp != null) rv.setImageViewBitmap(R.id.widget_item_image, bmp);

            Intent fill = new Intent();
            fill.putExtra("photo_path", f.getAbsolutePath());
            rv.setOnClickFillInIntent(R.id.widget_item_image, fill);
            return rv;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean hasStableIds() { return true; }
    }
}
