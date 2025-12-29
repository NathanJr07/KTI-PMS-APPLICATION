package com.example.kti_pms.ui.market;

import android.app.DatePickerDialog;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kti_pms.R;
import com.example.kti_pms.room.MarketEntity;
import com.example.kti_pms.viewmodel.MarketViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.UUID;

public class MarketFragment extends Fragment {

    private MarketViewModel mViewModel;

    private EditText etNama, etAlamat, etTanggalLahir, etJenis, etKodeTanaman, etUsia, etDiameter, etLuasLahan, etCatatan;
    private LinearLayout btnUploadFoto;
    private Button btnKirim;
    private TextView tvFileName;

    private Uri selectedImageUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_market, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MarketViewModel.class);

        initViews(view);
        initImagePicker();
        initListeners(view);
    }

    private void initViews(View v) {
        etNama = v.findViewById(R.id.etNama);
        etAlamat = v.findViewById(R.id.etAlamat);
        etTanggalLahir = v.findViewById(R.id.etTanggalLahir);
        etJenis = v.findViewById(R.id.etJenis);
        etKodeTanaman = v.findViewById(R.id.etKodeTanaman);
        etUsia = v.findViewById(R.id.etUsia);
        etDiameter = v.findViewById(R.id.etDiameter);
        etLuasLahan = v.findViewById(R.id.etLuasLahan);
        etCatatan = v.findViewById(R.id.etCatatan);

        btnUploadFoto = v.findViewById(R.id.btnUploadFoto);
        btnKirim = v.findViewById(R.id.btnkirim);
        tvFileName = v.findViewById(R.id.tvFileName);
    }

    private void initImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        tvFileName.setText(getFileNameFromUri(uri));
                        Toast.makeText(getContext(), "Foto berhasil dipilih!", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void initListeners(View root) {
        etTanggalLahir.setOnClickListener(v -> openDatePicker());
        btnUploadFoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnKirim.setOnClickListener(v -> collectDataAndSubmit());

        root.setOnTouchListener((v, event) -> {
            hideKeyboard();
            return false;
        });
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = "selected_image.jpg";

        Cursor cursor = requireContext().getContentResolver()
                .query(uri, null, null, null, null);

        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex);
            }
            cursor.close();
        }
        return fileName;
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int y = calendar.get(Calendar.YEAR);
        int m = calendar.get(Calendar.MONTH);
        int d = calendar.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(
                getContext(),
                (view, year, month, day) ->
                        etTanggalLahir.setText(day + "/" + (month + 1) + "/" + year),
                y, m, d
        ).show();
    }

    // =================================
    // COPY FILE FOTO KE INTERNAL DIR
    // =================================
    private String copyImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            if (inputStream == null) return "default_tree";

            String fileName = "IMG_" + UUID.randomUUID().toString() + ".jpg";
            File file = new File(requireContext().getFilesDir(), fileName);

            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;

            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return "default_tree";
        }
    }

    // =================================
    // SUBMIT FORM
    // =================================
    private void collectDataAndSubmit() {
        String nama = etNama.getText().toString().trim();
        String alamat = etAlamat.getText().toString().trim();
        String tgl = etTanggalLahir.getText().toString().trim();
        String jenis = etJenis.getText().toString().trim();
        String kode = etKodeTanaman.getText().toString().trim();
        String usia = etUsia.getText().toString().trim();
        String diameter = etDiameter.getText().toString().trim();
        String luas = etLuasLahan.getText().toString().trim();
        String catatan = etCatatan.getText().toString().trim();

        if (nama.isEmpty()) {
            Toast.makeText(getContext(), "Nama wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (kode.isEmpty()) {
            Toast.makeText(getContext(), "Kode tanaman wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = UUID.randomUUID().toString();

        // foto (copy internal)
        String fotoPath = (selectedImageUri == null)
                ? "default_tree"
                : copyImageToInternalStorage(selectedImageUri);

        /*
         * MARKETENTITY constructor expects:
         * MarketEntity(String id, String nama, String jenis, String volume,
         *              String harga, String tanggal, String imagePath, String status)
         *
         * We'll map:
         *  - volume  = kode (etKodeTanaman)
         *  - harga   = usia (no explicit price field in form)
         *  - tanggal = tgl
         *  - imagePath = fotoPath
         *  - status = "Pending"
         */

        MarketEntity market = new MarketEntity(
                id,
                nama,
                jenis,
                kode,       // volume
                usia,       // harga
                tgl,        // tanggal
                fotoPath,   // imagePath
                "Pending"   // status
        );

        mViewModel.insert(market);

        Toast.makeText(getContext(), "Data berhasil dikirim!", Toast.LENGTH_SHORT).show();
        resetForm();
    }

    private void resetForm() {
        etNama.setText("");
        etAlamat.setText("");
        etTanggalLahir.setText("");
        etJenis.setText("");
        etKodeTanaman.setText("");
        etUsia.setText("");
        etDiameter.setText("");
        etLuasLahan.setText("");
        etCatatan.setText("");

        selectedImageUri = null;
        tvFileName.setText("Belum ada file dipilih");
    }

    private void hideKeyboard() {
        if (getActivity() == null) return;

        View view = getActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);

            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
            view.clearFocus();
        }
    }
}
