package com.example.kti_pms;

import android.app.DatePickerDialog;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.kti_pms.Admin.data.DataAdminFragment;
import com.example.kti_pms.room.AppDatabase;
import com.example.kti_pms.room.TreeDao;
import com.example.kti_pms.room.TreeEntity;
import com.example.kti_pms.util.ImageHelper;

import java.io.File;
import java.util.Calendar;

public class fragment_update_tree extends Fragment {

    private String treeId;

    private EditText etName, etCode, etDate, etDiameter, etLocation, etPic, etDesc;
    private ImageView imgPreview;

    private String currentImagePath = null;

    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    public fragment_update_tree() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Permission launcher (Android 13+)
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        pickImageLauncher.launch("image/*");
                    } else {
                        Toast.makeText(requireContext(), "Izin dibutuhkan untuk memilih foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Image pick launcher — when user picks, immediately save to internal storage
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && isAdded()) {
                        // create filename using treeId (if available) or timestamp
                        String fileName = (treeId != null ? treeId : "tree") + "_" + System.currentTimeMillis() + ".jpg";
                        String savedPath = ImageHelper.saveImageToInternal(requireContext(), uri, fileName);
                        if (savedPath != null) {
                            currentImagePath = savedPath;
                            // set preview (on UI thread)
                            if (imgPreview != null) {
                                imgPreview.setImageBitmap(BitmapFactory.decodeFile(currentImagePath));
                                imgPreview.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(getContext(), "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_update_tree, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            treeId = getArguments().getString("TREE_ID");
        }

        etName = view.findViewById(R.id.etNameUpdate);
        etCode = view.findViewById(R.id.etCodeUpdate);
        etDate = view.findViewById(R.id.etDateUpdate);
        etDiameter = view.findViewById(R.id.etDiameterUpdate);
        etLocation = view.findViewById(R.id.etLocationUpdate);
        etPic = view.findViewById(R.id.etPicUpdate);
        etDesc = view.findViewById(R.id.etDescUpdate);
        imgPreview = view.findViewById(R.id.imgPreviewUpdate);

        Button btnUpdate = view.findViewById(R.id.btnUpdate);
        ImageView btnBack = view.findViewById(R.id.btnBackUpdate);

        // Load existing data via LiveData observer (no manual threads)
        loadExistingData();

        etDate.setOnClickListener(v -> openDatePicker());

        // open gallery with permission check
        imgPreview.setOnClickListener(v -> openGalleryWithPermission());

        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        btnUpdate.setOnClickListener(v -> updateData());
    }

    private void openGalleryWithPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(requireContext(),
                    android.Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {

                requestPermissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES);
                return;
            }
        }
        pickImageLauncher.launch("image/*");
    }

    private void loadExistingData() {
        if (treeId == null) return;

        TreeDao dao = AppDatabase.getInstance(requireContext()).treeDao();

        // Observe LiveData<TreeEntity> — use viewLifecycleOwner so observer is lifecycle-aware
        dao.getById(treeId).observe(getViewLifecycleOwner(), new Observer<TreeEntity>() {
            @Override
            public void onChanged(TreeEntity tree) {
                if (tree == null) return;

                etName.setText(tree.getName());
                etCode.setText(tree.getCode());
                etDate.setText(tree.getDate());
                etDiameter.setText(tree.getDiameter());
                etLocation.setText(tree.getLocation());
                etPic.setText(tree.getPic());
                etDesc.setText(tree.getDesc());

                currentImagePath = tree.getImagePath();

                if (currentImagePath != null && !currentImagePath.trim().isEmpty()) {

                    File f = new File(currentImagePath);

                    if (f.exists()) {
                        imgPreview.setImageBitmap(BitmapFactory.decodeFile(currentImagePath));
                        imgPreview.setVisibility(View.VISIBLE);
                    } else {
                        // if stored path is content:// (unlikely if saved to internal) try to copy it
                        if (currentImagePath.startsWith("content://")) {
                            try {
                                Uri uri = Uri.parse(currentImagePath);
                                String newPath = ImageHelper.saveImageToInternal(
                                        requireContext(),
                                        uri,
                                        (treeId != null ? treeId : "tree") + "_" + System.currentTimeMillis() + ".jpg"
                                );

                                if (newPath != null) {
                                    currentImagePath = newPath;
                                    imgPreview.setImageBitmap(BitmapFactory.decodeFile(newPath));
                                    imgPreview.setVisibility(View.VISIBLE);
                                } else {
                                    currentImagePath = null;
                                }
                            } catch (Exception ignored) {
                                currentImagePath = null;
                            }
                        } else {
                            currentImagePath = null;
                        }
                    }
                } else {
                    imgPreview.setImageResource(R.drawable.default_tree);
                }
            }
        });
    }

    private void updateData() {

        if (etName.getText().toString().trim().isEmpty()) {
            Toast.makeText(getContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        // update on background thread (Room requires not on main for blocking operations)
        new Thread(() -> {
            TreeDao dao = AppDatabase.getInstance(requireContext()).treeDao();

            TreeEntity updated = new TreeEntity(
                    treeId,
                    etName.getText().toString(),
                    etCode.getText().toString(),
                    etDate.getText().toString(),
                    etDiameter.getText().toString(),
                    etLocation.getText().toString(),
                    etPic.getText().toString(),
                    etDesc.getText().toString(),
                    currentImagePath == null ? "" : currentImagePath
            );

            dao.update(updated);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), "Data berhasil diupdate!", Toast.LENGTH_SHORT).show();

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new DataAdminFragment())
                        .commit();
            });
        }).start();
    }

    private void openDatePicker() {
        final Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH), d = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(
                requireContext(),
                (view, yy, mm, dd) -> etDate.setText(dd + "/" + (mm + 1) + "/" + yy),
                y, m, d
        ).show();
    }
}
