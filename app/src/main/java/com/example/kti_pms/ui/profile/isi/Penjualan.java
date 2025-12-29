package com.example.kti_pms.ui.profile.isi;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kti_pms.R;
import com.example.kti_pms.adapter.UserPenjualanAdapter;
import com.example.kti_pms.room.AppDatabase;
import com.example.kti_pms.room.MarketEntity;

import java.util.ArrayList;
import java.util.List;

public class Penjualan extends AppCompatActivity {

    RecyclerView rvPenjualanUser;
    RadioGroup rgStatus;
    RadioButton rbSemua, rbBelum, rbDisetujui;

    UserPenjualanAdapter adapter;
    List<MarketEntity> allList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_penjualan);

        // INIT VIEW
        rvPenjualanUser = findViewById(R.id.rvPenjualanUser);
        rgStatus = findViewById(R.id.rgStatusUser);
        rbSemua = findViewById(R.id.rbSemuaUsr);
        rbBelum = findViewById(R.id.rbBelumUsr);
        rbDisetujui = findViewById(R.id.rbDisetujuiUsr);

        // ==============================
        // INISIALISASI ADAPTER
        // ==============================
        adapter = new UserPenjualanAdapter(this, new ArrayList<>());
        rvPenjualanUser.setAdapter(adapter);
        rvPenjualanUser.setLayoutManager(new LinearLayoutManager(this));

        // ==============================
        // TAMBAHAN: TOMBOL BACK
        // ==============================
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // AMBIL DATA DARI ROOM
        AppDatabase.getInstance(this)
                .marketDao()
                .getAllMarkets()
                .observe(this, markets -> {
                    allList = markets;
                    filterStatus(); // update tampilan sesuai radio button
                });

        // EVENT RADIO GROUP
        rgStatus.setOnCheckedChangeListener((group, checkedId) -> filterStatus());
    }

    private void filterStatus() {
        if (allList == null) return;

        List<MarketEntity> filtered = new ArrayList<>();

        if (rbSemua.isChecked()) {

            filtered = allList;

        } else if (rbBelum.isChecked()) {

            for (MarketEntity m : allList) {
                if (!"Disetujui".equalsIgnoreCase(m.getStatus())) {
                    filtered.add(m);
                }
            }

        } else if (rbDisetujui.isChecked()) {

            for (MarketEntity m : allList) {
                if ("Disetujui".equalsIgnoreCase(m.getStatus())) {
                    filtered.add(m);
                }
            }
        }

        adapter.updateList(filtered);
    }
}
