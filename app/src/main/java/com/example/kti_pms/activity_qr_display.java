package com.example.kti_pms;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class activity_qr_display extends AppCompatActivity {

    private ImageView qrImage;
    private Bitmap generatedQR;

    private static final int REQUEST_WRITE_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qr_display);

        // Insets fix
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        // View
        ImageButton back = findViewById(R.id.btn_back_qr);
        qrImage = findViewById(R.id.qrImage);
        Button btnDownload = findViewById(R.id.btnDownload);

        back.setOnClickListener(v -> finish());

        // Ambil konten QR
        String qrContent = getIntent().getStringExtra("QR_CONTENT");
        if (qrContent == null) qrContent = "NO_DATA";

        // Generate QR
        generateQRCode(qrContent);

        // Tombol download
        btnDownload.setOnClickListener(v -> {
            if (generatedQR == null) {
                Toast.makeText(this, "QR belum terbentuk", Toast.LENGTH_SHORT).show();
                return;
            }

            // Izin untuk Android < 13
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            REQUEST_WRITE_PERMISSION);

                    return;
                }
            }

            // Simpan ke galeri
            saveImageToGallery();
        });
    }

    // ======================================================================
    //                         QR GENERATOR — FINAL FIXED
    // ======================================================================
    private void generateQRCode(String text) {
        try {
            int size = 1200; // ukuran besar — scanner lebih mudah membaca

            QRCodeWriter writer = new QRCodeWriter();

            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // high quality
            hints.put(EncodeHintType.MARGIN, 4); // quiet zone lebih besar

            var matrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size, hints);

            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);

            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bmp.setPixel(x, y, matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }

            generatedQR = bmp;

            // Super penting → hindari QR mengecil/dicrop oleh ImageView
            qrImage.setAdjustViewBounds(true);
            qrImage.setScaleType(ImageView.ScaleType.FIT_CENTER);

            qrImage.setImageBitmap(bmp);

        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    // ======================================================================
    //                           SAVE IMAGE
    // ======================================================================
    private void saveImageToGallery() {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "Tree_QR_" + System.currentTimeMillis() + ".png");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/KTIPMS/");

            var resolver = getContentResolver();
            var uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri == null) {
                Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
                return;
            }

            OutputStream out = resolver.openOutputStream(uri);
            generatedQR.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();

            Toast.makeText(this, "Berhasil disimpan ke galeri!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
        }
    }

    // ======================================================================
    //                     PERMISSION RESULT
    // ======================================================================
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_WRITE_PERMISSION) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                saveImageToGallery();

            } else {
                Toast.makeText(this, "Izin ditolak!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
