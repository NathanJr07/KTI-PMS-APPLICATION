package com.example.kti_pms;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.animation.AlphaAnimation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.kti_pms.viewmodel.TreeViewModel;

import java.io.File;

public class SeeMore extends AppCompatActivity {

    private ImageView ivTree;
    private TextView tvName, tvCode, tvTanggal, tvDiameter, tvLokasi, tvPenanggung, tvDesc;

    private TreeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_see_more);

        ImageButton back = findViewById(R.id.btn_back);
        back.setOnClickListener(v -> finish());

        ivTree = findViewById(R.id.iv_tree);
        tvName = findViewById(R.id.tv_name);
        tvCode = findViewById(R.id.value_kode);
        tvTanggal = findViewById(R.id.value_tanggal);
        tvDiameter = findViewById(R.id.value_diameter);
        tvLokasi = findViewById(R.id.value_lokasi);
        tvPenanggung = findViewById(R.id.value_penanggung);
        tvDesc = findViewById(R.id.tv_description);

        viewModel = new ViewModelProvider(this).get(TreeViewModel.class);

        String treeId = null;

        Uri data = getIntent().getData();
        if (data != null) {
            treeId = data.getQueryParameter("id");
            Log.d("SeeMore", "DeepLink ID: " + treeId);
        }

        if (treeId == null) {
            treeId = getIntent().getStringExtra("TREE_ID");
            Log.d("SeeMore", "Extra TREE_ID: " + treeId);
        }

        if (treeId == null) {
            treeId = getIntent().getStringExtra("PLANT_ID");
            Log.d("SeeMore", "Extra PLANT_ID: " + treeId);
        }

        if (treeId == null || treeId.isEmpty()) {
            Log.e("SeeMore", "ERROR: Tree ID TIDAK DITEMUKAN");
            finish();
            return;
        }

        observeTreeData(treeId);

        // ====================================================
        // 🔥 Tambahan 1: Klik gambar -> buka FullImageActivity
        // ====================================================
        ivTree.setOnClickListener(v -> {
            Intent intent = new Intent(SeeMore.this, FullImageActivity.class);
            intent.putExtra("image_path", (String) ivTree.getTag()); // safe
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void observeTreeData(String id) {

        viewModel.getById(id).observe(this, tree -> {

            if (tree == null) {
                Log.e("SeeMore", "ERROR: Data Tree NULL untuk ID " + id);
                return;
            }

            tvName.setText(tree.getName());
            tvCode.setText(tree.getCode());
            tvTanggal.setText(tree.getDate());
            tvDiameter.setText(tree.getDiameter());
            tvLokasi.setText(tree.getLocation());
            tvPenanggung.setText(tree.getPic());
            tvDesc.setText(tree.getDesc());

            String imagePath = tree.getImagePath();

            if (imagePath != null && !imagePath.isEmpty()) {
                File file = new File(imagePath);
                if (file.exists()) {

                    // Tampilkan gambar
                    ivTree.setImageBitmap(BitmapFactory.decodeFile(imagePath));
                    ivTree.setTag(imagePath);

                    // =========================================
                    // 🔥 Tambahan 2: Animasi Popup Fade-in
                    // =========================================
                    AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
                    fadeIn.setDuration(300);
                    ivTree.startAnimation(fadeIn);

                } else {
                    ivTree.setImageResource(R.drawable.default_tree);
                    ivTree.setTag(null);
                }
            } else {
                ivTree.setImageResource(R.drawable.default_tree);
                ivTree.setTag(null);
            }
        });
    }
}
