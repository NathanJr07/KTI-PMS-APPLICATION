package com.example.kti_pms;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.text.method.DigitsKeyListener;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.Toast;

import com.example.kti_pms.databinding.FragmentCreateTreeBinding;
import com.example.kti_pms.room.TreeEntity;
import com.example.kti_pms.util.ImageHelper;
import com.example.kti_pms.viewmodel.TreeViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class fragment_create_tree extends Fragment {

    private FragmentCreateTreeBinding binding;
    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    private String selectedImageSavedPath = null;

    private TreeViewModel viewModel;
    private final Locale LOCALE_ID = new Locale("id", "ID");

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        pickImageLauncher.launch("image/*");
                    } else {
                        Toast.makeText(requireContext(), "Izin diperlukan untuk memilih foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Pick image launcher
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && getContext() != null) {

                        String fileName = "tree_" + System.currentTimeMillis() + ".jpg";

                        String savedPath = ImageHelper.saveImageToInternal(requireContext(), uri, fileName);
                        if (savedPath != null) {
                            selectedImageSavedPath = savedPath;

                            binding.imgPreview.setImageBitmap(android.graphics.BitmapFactory.decodeFile(savedPath));
                            binding.imgPreview.setVisibility(View.VISIBLE);
                            binding.tvAddPhoto.setVisibility(View.GONE);
                        } else {
                            Toast.makeText(requireContext(), "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentCreateTreeBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(TreeViewModel.class);

        // FOTO
        binding.photoBox.setOnClickListener(v -> chooseImage());

        // TANGGAL
        binding.etDate.setOnClickListener(v -> showDatePicker());

        // ANGKA DIAMETER
        binding.etDiameter.setKeyListener(DigitsKeyListener.getInstance("0123456789."));

        // SIMPAN DATA
        binding.btnSave.setOnClickListener(v -> saveTree());

        // QR Button (nanti dipakai)
        binding.btnGenerate.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Fitur generate QR akan dihubungkan setelah create selesai", Toast.LENGTH_SHORT).show()
        );

        // BACK BUTTON
        binding.btnBackCreate.setOnClickListener(v -> goBack());

        // TOUCH HIDE KEYBOARD
        binding.getRoot().setOnTouchListener((v, event) -> {
            hideKeyboard();
            return false;
        });

        return binding.getRoot();
    }

    // ========================== PICK IMAGE ==========================
    private void chooseImage() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(requireContext(),
                    android.Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES);
                return;
            }
        }

        pickImageLauncher.launch("image/*");
    }

    // ========================== DATE PICKER ==========================
    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();

        DatePickerDialog dpd = new DatePickerDialog(requireContext(),
                (DatePicker view, int y, int m, int d) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(y, m, d);

                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", LOCALE_ID);
                    binding.etDate.setText(sdf.format(chosen.getTime()));
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH));

        dpd.getDatePicker().setMaxDate(System.currentTimeMillis());
        dpd.show();
    }

    // ========================== SAVE TREE ==========================
    private void saveTree() {

        String name = binding.etName.getText().toString().trim();
        String code = binding.etCode.getText().toString().trim();
        String date = binding.etDate.getText().toString().trim();
        String diameter = binding.etDiameter.getText().toString().trim();
        String location = binding.etLocation.getText().toString().trim();
        String pic = binding.etPic.getText().toString().trim();
        String desc = binding.etDesc.getText().toString().trim();

        if (name.isEmpty() || code.isEmpty()) {
            Toast.makeText(requireContext(), "Nama dan kode pohon wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!diameter.isEmpty() && !diameter.contains("cm")) {
            diameter = diameter + " cm";
        }

        binding.btnSave.setEnabled(false);
        binding.btnSave.setText("Menyimpan...");

        String id = UUID.randomUUID().toString();

        TreeEntity tree = new TreeEntity(
                id,
                name,
                code,
                date,
                diameter,
                location,
                pic,
                desc,
                selectedImageSavedPath == null ? "" : selectedImageSavedPath
        );

        viewModel.insert(tree);

        onSavedSuccess();
    }

    private void onSavedSuccess() {
        enableSaveButton();
        Toast.makeText(requireContext(), "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
        resetForm();
    }

    private void resetForm() {

        binding.etName.setText("");
        binding.etCode.setText("");
        binding.etDate.setText("");
        binding.etDiameter.setText("");
        binding.etLocation.setText("");
        binding.etPic.setText("");
        binding.etDesc.setText("");

        selectedImageSavedPath = null;
        binding.imgPreview.setVisibility(View.GONE);
        binding.tvAddPhoto.setVisibility(View.VISIBLE);
    }

    private void enableSaveButton() {
        binding.btnSave.setEnabled(true);
        binding.btnSave.setText("Simpan");
    }

    private void hideKeyboard() {
        if (getActivity() == null) return;

        View view = getActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
        }
    }

    private void goBack() {
        requireActivity().getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
