package com.foto.widget;

import android.graphics.*;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class FullscreenActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String path = getIntent().getStringExtra("photo_path");

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);

        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (path != null) {
            Bitmap bmp = BitmapFactory.decodeFile(path);
            if (bmp != null) iv.setImageBitmap(bmp);
        }
        iv.setOnClickListener(v -> finish());
        root.addView(iv, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Button closeBtn = new Button(this);
        closeBtn.setText("✕ Închide");
        closeBtn.setBackgroundColor(0xAA222222);
        closeBtn.setTextColor(0xFFFFFFFF);
        closeBtn.setOnClickListener(v -> finish());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.setMargins(24, 64, 24, 24);
        root.addView(closeBtn, lp);

        setContentView(root);
    }
}
