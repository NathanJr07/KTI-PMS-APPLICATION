package com.example.kti_pms;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * FullImageActivity
 *
 * - Tidak mengandalkan PhotoView di kode agar tetap compile bila dependency belum sync.
 * - Layout tetap boleh menggunakan <com.github.chrisbanes.photoview.PhotoView ... />
 *   karena PhotoView extends ImageView. Di runtime, jika dependency tersedia, pinch-zoom
 *   akan aktif. Jika tidak, tetap bekerja sebagai ImageView biasa.
 *
 * - Menerima dua key intent: "IMAGE_PATH" (lama) atau "image_path" (dari SeeMore).
 * - Menjalankan animasi pop-up saat ditampilkan dan fade saat close.
 */
public class FullImageActivity extends AppCompatActivity {

    // gunakan ImageView (PhotoView extends ImageView; ini aman)
    private ImageView fullImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_full_image);

        // apply edge-to-edge paddings
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        // init views
        fullImageView = findViewById(R.id.fullImageView);
        ImageButton btnClose = findViewById(R.id.btn_close);

        // Ambil path dari Intent -> terima dua kemungkinan key
        String path = getIntent().getStringExtra("IMAGE_PATH");   // key lama
        if (path == null || path.isEmpty()) {
            path = getIntent().getStringExtra("image_path");       // key baru dari SeeMore
        }

        // set image jika tersedia
        if (path != null && !path.isEmpty()) {
            try {
                fullImageView.setImageBitmap(BitmapFactory.decodeFile(path));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Animasi pop-up (fade + scale)
        applyPopupAnimation();

        // close button: animasi keluar yang halus
        btnClose.setOnClickListener(v -> {
            // finish activity with fade out
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void applyPopupAnimation() {
        // Fade-in
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(200);
        fade.setFillAfter(true);

        // Scale animasi pop / zoom dari 80% → 100%
        ScaleAnimation scale = new ScaleAnimation(
                0.8f, 1f,
                0.8f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        );
        scale.setDuration(200);
        scale.setFillAfter(true);

        // start animations
        fullImageView.startAnimation(fade);
        fullImageView.startAnimation(scale);
    }
}
