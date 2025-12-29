package com.example.kti_pms.Admin.scan;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Vibrator;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.kti_pms.SeeMore;
import com.example.kti_pms.databinding.FragmentScanAdminBinding;
import com.example.kti_pms.room.TreeEntity;
import com.example.kti_pms.viewmodel.TreeViewModel;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.BarcodeView;

import java.util.List;

public class ScanAdminFragment extends Fragment {

    private FragmentScanAdminBinding binding;
    private static final int CAMERA_REQUEST = 100;
    private boolean scanning = false;
    private TreeViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentScanAdminBinding.inflate(inflater, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(TreeViewModel.class);

        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST);

        } else {
            startScanner();
        }

        return binding.getRoot();
    }

    private void startScanner() {
        BarcodeView camera = binding.cameraPreviewAdmin;

        camera.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {

                String text = result.getText();
                if (text == null || scanning) return;

                scanning = true;
                vibrate();

                // =============================================================
                // 🔥 1. DEEP LINK BARU → kti://tree?id=xxx
                // =============================================================
                if (text.startsWith("kti://tree")) {

                    String id = null;

                    try {
                        android.net.Uri uri = android.net.Uri.parse(text);
                        id = uri.getQueryParameter("id");
                    } catch (Exception ignored) {}

                    if (id != null && !id.trim().isEmpty()) {
                        openSeeMoreById(id);
                        return;
                    }

                    Toast.makeText(requireContext(), "QR tidak valid", Toast.LENGTH_LONG).show();
                    scanning = false;
                    return;
                }

                // =============================================================
                // 🔥 2. FORMAT LAMA → TREE_DETAIL:CODE
                // =============================================================
                if (text.startsWith("TREE_DETAIL:")) {

                    String code = text.replace("TREE_DETAIL:", "").trim();

                    final Observer<List<TreeEntity>> obs = new Observer<List<TreeEntity>>() {
                        @Override
                        public void onChanged(List<TreeEntity> trees) {

                            viewModel.getAllTrees().removeObserver(this);

                            if (trees == null || trees.isEmpty()) {
                                Toast.makeText(requireContext(),
                                        "Data tidak ditemukan untuk kode: " + code,
                                        Toast.LENGTH_LONG).show();
                                scanning = false;
                                return;
                            }

                            TreeEntity match = null;
                            for (TreeEntity t : trees) {
                                if (t != null && t.getCode() != null &&
                                        t.getCode().trim().equalsIgnoreCase(code)) {
                                    match = t;
                                    break;
                                }
                            }

                            if (match == null) {
                                Toast.makeText(requireContext(),
                                        "Data tidak ditemukan untuk kode: " + code,
                                        Toast.LENGTH_LONG).show();
                                scanning = false;
                                return;
                            }

                            openSeeMore(match);
                            scanning = false;
                        }
                    };

                    viewModel.getAllTrees().observe(getViewLifecycleOwner(), obs);
                    return;
                }

                Toast.makeText(requireContext(), "QR Tidak Dikenali: " + text, Toast.LENGTH_LONG).show();
                scanning = false;
            }
        });

        camera.resume();
    }

    private void openSeeMore(TreeEntity m) {
        Intent i = new Intent(requireContext(), SeeMore.class);
        i.putExtra("TREE_ID", m.getId());
        startActivity(i);
    }

    private void openSeeMoreById(String id) {
        Intent i = new Intent(requireContext(), SeeMore.class);
        i.putExtra("TREE_ID", id);
        startActivity(i);
    }

    private void vibrate() {
        Vibrator v = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.vibrate(80);
    }

    @Override
    public void onResume() {
        super.onResume();
        scanning = false;
        if (binding != null) binding.cameraPreviewAdmin.resume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) binding.cameraPreviewAdmin.pause();
    }
}
