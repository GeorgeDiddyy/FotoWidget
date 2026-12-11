package com.foto.widget;

import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.util.*;

public class FullscreenActivity extends AppCompatActivity {
    private final List<File> photos = new ArrayList<>();
    private int currentIdx = 0;
    private ImageView imageView;
    private TextView counterView;
    private float downX = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        File[] raw = MainActivity.getPhotosDir(this).listFiles();
        if (raw != null) {
            Arrays.sort(raw, Comparator.comparingLong(File::lastModified));
            Collections.addAll(photos, raw);
        }
        currentIdx = getIntent().getIntExtra("start_idx", 0);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);

        imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(imageView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        counterView = new TextView(this);
        counterView.setTextColor(0xFFFFFFFF);
        counterView.setTextSize(15);
        counterView.setBackgroundColor(0x88000000);
        counterView.setPadding(24, 10, 24, 10);
        FrameLayout.LayoutParams lpCnt = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lpCnt.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lpCnt.setMargins(0, 0, 0, 64);
        root.addView(counterView, lpCnt);

        Button closeBtn = new Button(this);
        closeBtn.setText("✕");
        closeBtn.setTextSize(18);
        closeBtn.setBackgroundColor(0xAA222222);
        closeBtn.setTextColor(0xFFFFFFFF);
        closeBtn.setOnClickListener(v -> closeToHome());
        FrameLayout.LayoutParams lpClose = new FrameLayout.LayoutParams(120, 120);
        lpClose.gravity = Gravity.TOP | Gravity.END;
        lpClose.setMargins(24, 72, 24, 24);
        root.addView(closeBtn, lpClose);

        root.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getX();
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_UP) {
                float diffX = e.getX() - downX;
                if (Math.abs(diffX) > 90 && !photos.isEmpty()) {
                    currentIdx = (diffX < 0) ? (currentIdx + 1) : (currentIdx - 1);
                    showCurrent();
                }
                return true;
            }
            return false;
        });

        setContentView(root);
        showCurrent();
    }

    private void showCurrent() {
        if (photos.isEmpty()) {
            closeToHome();
            return;
        }
        int count = photos.size();
        currentIdx = ((currentIdx % count) + count) % count;
        Bitmap bmp = BitmapFactory.decodeFile(photos.get(currentIdx).getAbsolutePath());
        if (bmp != null) imageView.setImageBitmap(bmp);
        counterView.setText((currentIdx + 1) + " / " + count);
    }

    private void closeToHome() {
        finishAndRemoveTask();
    }
}
