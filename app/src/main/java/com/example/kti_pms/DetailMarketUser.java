package com.example.kti_pms;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.kti_pms.room.MarketEntity;
import com.example.kti_pms.viewmodel.MarketViewModel;

import java.io.File;

public class DetailMarketUser extends AppCompatActivity {

    private TextView tvNama, tvAlamat, tvTanggal, tvJenis, tvKode, tvUsia, tvDiameter, tvLuas, tvCatatan;
    private ImageView ivFoto;
    private MarketViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_market_user);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_user), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        tvNama = findViewById(R.id.tvDetailNamaUser);
        tvAlamat = findViewById(R.id.tvDetailAlamatUser);
        tvTanggal = findViewById(R.id.tvDetailTanggalUser);
        tvJenis = findViewById(R.id.tvDetailJenisUser);
        tvKode = findViewById(R.id.tvDetailKodeUser);
        tvUsia = findViewById(R.id.tvDetailUsiaUser);
        tvDiameter = findViewById(R.id.tvDetailDiameterUser);
        tvLuas = findViewById(R.id.tvDetailLuasUser);
        tvCatatan = findViewById(R.id.tvDetailCatatanUser);
        ivFoto = findViewById(R.id.ivDetailFotoUser);

        ImageButton btnBack = findViewById(R.id.btn_back_user);
        btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(MarketViewModel.class);

        String marketId = getIntent().getStringExtra("market_id");
        if (marketId == null) {
            finish();
            return;
        }

        viewModel.getMarketById(marketId).observe(this, market -> {
            if (market != null) {
                bindToUI(market);
            }
        });

        // ================================
        // TAMBAHAN: klik gambar → fullscreen
        // ================================
        ivFoto.setOnClickListener(v -> {
            String imagePath = (String) ivFoto.getTag();
            if (imagePath == null || imagePath.isEmpty()) return;

            Intent intent = new Intent(DetailMarketUser.this, FullImageActivity.class);
            intent.putExtra("IMAGE_PATH", imagePath);
            startActivity(intent);
        });
    }

    private void bindToUI(MarketEntity m) {

        tvNama.setText(nullToDash(m.getNama()));
        tvAlamat.setText(nullToDash(m.getHarga()));
        tvTanggal.setText(nullToDash(m.getTanggal()));
        tvJenis.setText(nullToDash(m.getJenis()));
        tvKode.setText(nullToDash(m.getVolume()));

        // User tidak perlu detail pohon
        tvUsia.setText("-");
        tvDiameter.setText("-");
        tvLuas.setText("-");
        tvCatatan.setText("-");

        // FOTO
        String fotoPath = m.getImagePath();

        try {
            if (fotoPath != null && !fotoPath.isEmpty() && !fotoPath.equals("default_tree")) {

                File img = new File(fotoPath);

                if (img.exists()) {
                    ivFoto.setImageBitmap(BitmapFactory.decodeFile(fotoPath));
                    ivFoto.setTag(fotoPath);

                    // ANIMASI FADE (sama dengan admin)
                    AlphaAnimation fade = new AlphaAnimation(0f, 1f);
                    fade.setDuration(300);
                    ivFoto.startAnimation(fade);

                } else {
                    ivFoto.setImageResource(R.drawable.default_tree);
                    ivFoto.setTag(null);
                }

            } else {
                ivFoto.setImageResource(R.drawable.default_tree);
                ivFoto.setTag(null);
            }
        } catch (Exception e) {
            ivFoto.setImageResource(R.drawable.default_tree);
            ivFoto.setTag(null);
        }
    }

    private String nullToDash(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }
}
