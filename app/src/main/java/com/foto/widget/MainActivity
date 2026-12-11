package com.foto.widget;

import android.appwidget.AppWidgetManager;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {
    private LinearLayout listLayout;

    private final ActivityResultLauncher<String> pickImages = registerForActivityResult(
        new ActivityResultContracts.GetMultipleContents(),
        uris -> {
            if (uris != null && !uris.isEmpty()) {
                for (Uri uri : uris) saveImageLocally(uri);
                refreshList();
                updateWidgets();
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 80, 40, 40);
        root.setBackgroundColor(0xFF121212);

        TextView title = new TextView(this);
        title.setText("🖼️ Galerie Swipe Widget");
        title.setTextSize(22);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(0, 0, 0, 24);
        root.addView(title);

        Button btnAdd = new Button(this);
        btnAdd.setText("➕ Adaugă poze din galerie");
        btnAdd.setBackgroundColor(0xFF00E676);
        btnAdd.setTextColor(0xFF000000);
        btnAdd.setOnClickListener(v -> pickImages.launch("image/*"));
        root.addView(btnAdd);

        TextView hint = new TextView(this);
        hint.setText("După ce adaugi poze, ține apăsat pe ecranul Home -> Widgeturi -> trage 'Galerie Swipe' și redimensionează-l.");
        hint.setTextColor(0xFFAAAAAA);
        hint.setTextSize(13);
        hint.setPadding(0, 20, 0, 24);
        root.addView(hint);

        ScrollView scroll = new ScrollView(this);
        listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listLayout);
        root.addView(scroll);

        setContentView(root);
        refreshList();
    }

    public static File getPhotosDir(Context ctx) {
        File dir = new File(ctx.getFilesDir(), "widget_photos");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private void saveImageLocally(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return;
            File outFile = new File(getPhotosDir(this), "img_" + System.currentTimeMillis() + "_" + new Random().nextInt(999) + ".jpg");
            try (OutputStream out = new FileOutputStream(outFile)) {
                byte[] buf = new byte[4096];
                int len;
                while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            }
        } catch (Exception ignored) {}
    }

    private void refreshList() {
        listLayout.removeAllViews();
        File[] files = getPhotosDir(this).listFiles();
        if (files == null || files.length == 0) {
            TextView empty = new TextView(this);
            empty.setText("Nicio poză adăugată încă.");
            empty.setTextColor(0xFF888888);
            listLayout.addView(empty);
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(20, 16, 20, 16);
            row.setBackgroundColor(0xFF1E1E1E);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 14);
            row.setLayoutParams(lp);

            TextView tv = new TextView(this);
            tv.setText("Poză #" + (i + 1) + " (" + (f.length() / 1024) + " KB)");
            tv.setTextColor(0xFFFFFFFF);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);

            Button del = new Button(this);
            del.setText("🗑️");
            del.setOnClickListener(v -> {
                f.delete();
                refreshList();
                updateWidgets();
            });
            row.addView(del);
            listLayout.addView(row);
        }
    }

    private void updateWidgets() {
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(this, PhotoWidgetProvider.class));
        mgr.notifyAppWidgetViewDataChanged(ids, R.id.widget_flipper);
        Intent intent = new Intent(this, PhotoWidgetProvider.class);
        intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        sendBroadcast(intent);
    }
}
