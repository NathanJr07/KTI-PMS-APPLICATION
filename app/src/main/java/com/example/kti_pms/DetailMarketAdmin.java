package com.example.kti_pms;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.kti_pms.room.MarketEntity;
import com.example.kti_pms.viewmodel.MarketViewModel;

import java.io.File;

public class DetailMarketAdmin extends AppCompatActivity {

    private TextView tvTitleNama, tvAlamat, tvTanggal, tvJenis, tvKode, tvUsia, tvDiameter, tvLuas, tvCatatan;
    private ImageView ivFoto;
    private Button btnApprove;

    private MarketViewModel viewModel;
    private MarketEntity currentMarket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_market_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        // Bind UI (sesuai layout yang kamu punya)
        tvTitleNama = findViewById(R.id.tvDetailNama);
        tvAlamat = findViewById(R.id.tvDetailAlamat);
        tvTanggal = findViewById(R.id.tvDetailTanggal);
        tvJenis = findViewById(R.id.tvDetailJenis);
        tvKode = findViewById(R.id.tvDetailKode);
        tvUsia = findViewById(R.id.tvDetailUsia);
        tvDiameter = findViewById(R.id.tvDetailDiameter);
        tvLuas = findViewById(R.id.tvDetailLuas);
        tvCatatan = findViewById(R.id.tvDetailCatatan);
        ivFoto = findViewById(R.id.ivDetailFoto);
        btnApprove = findViewById(R.id.btnApprove);

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(MarketViewModel.class);

        String marketId = getIntent().getStringExtra("market_id");
        if (marketId == null) {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel.getMarketById(marketId).observe(this, market -> {
            if (market == null) {
                Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show();
                return;
            }
            currentMarket = market;
            bindToUI(market);
        });

        // Klik gambar → fullscreen
        ivFoto.setOnClickListener(v -> {
            String imagePath = (String) ivFoto.getTag();
            if (imagePath == null || imagePath.isEmpty()) return;

            Intent intent = new Intent(DetailMarketAdmin.this, FullImageActivity.class);
            intent.putExtra("IMAGE_PATH", imagePath);
            startActivity(intent);
        });

        // Approve button
        btnApprove.setOnClickListener(v -> {
            if (currentMarket == null) return;

            // gunakan status (String) alih-alih boolean
            if (!"Disetujui".equalsIgnoreCase(currentMarket.getStatus())) {
                currentMarket.setStatus("Disetujui");
                viewModel.update(currentMarket);
                Toast.makeText(this, "Penjualan disetujui", Toast.LENGTH_SHORT).show();

                btnApprove.setEnabled(false);
                btnApprove.setText("Sudah Disetujui");
            } else {
                Toast.makeText(this, "Sudah disetujui sebelumnya", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindToUI(MarketEntity m) {

        // Mapping aman: gunakan getter yang pasti ada di entity-mu
        tvTitleNama.setText(nullToDash(m.getNama()));

        // tvAlamat di layout tidak punya padanan di entity; kita tempatkan harga (jika ada)
        // Jika kamu prefer tampilkan "-", ubah jadi nullToDash(null)
        tvAlamat.setText(nullToDash(m.getHarga())); // menampilkan harga di field alamat (fallback). Ubah jika mau.

        tvTanggal.setText(nullToDash(m.getTanggal()));
        tvJenis.setText(nullToDash(m.getJenis()));

        // tvKode di layout: pakai volume sebagai pengganti "kode tanaman"
        tvKode.setText(nullToDash(m.getVolume()));

        // Fields lain di layout yang tidak punya pasangan di entity → tampilkan dash
        tvUsia.setText("-");       // tidak ada mapping di entity saat ini
        tvDiameter.setText("-");   // tidak ada mapping di entity saat ini
        tvLuas.setText("-");       // tidak ada mapping di entity saat ini
        tvCatatan.setText("-");    // tidak ada mapping di entity saat ini

        // FOTO
        String fotoPath = m.getImagePath();

        try {
            if (fotoPath != null && !fotoPath.isEmpty() && !fotoPath.equals("default_tree")) {

                File imgFile = new File(fotoPath);

                if (imgFile.exists()) {
                    ivFoto.setImageBitmap(BitmapFactory.decodeFile(fotoPath));
                    ivFoto.setTag(fotoPath);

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

        // APPROVE STATUS -> pakai status string
        if ("Disetujui".equalsIgnoreCase(m.getStatus())) {
            btnApprove.setEnabled(false);
            btnApprove.setText("Sudah Disetujui");
        } else {
            btnApprove.setEnabled(true);
            btnApprove.setText("Setujui");
        }
    }

    private String nullToDash(String val) {
        return (val != null && !val.trim().isEmpty()) ? val : "-";
    }
}
