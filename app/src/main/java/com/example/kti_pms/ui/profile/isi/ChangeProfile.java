package com.example.kti_pms.ui.profile.isi;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.bumptech.glide.request.RequestOptions;
import com.example.kti_pms.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.FileOutputStream;

public class ChangeProfile extends AppCompatActivity {

    private static final int REQ_PICK_IMAGE = 2001;
    private static final String PREFS_NAME = "UserProfile";
    private static final String PREF_KEY_IMG_TS = "profile_updated_ts";

    private Uri selectedImageUri;
    private ImageButton btnBack;
    private ImageView ivPhoto;
    private EditText etNama, etEmail, etPassword, etRePassword;
    private Button btnSave;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    private File profileFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_change_profile);

        btnBack = findViewById(R.id.btn_back_change);
        ivPhoto = findViewById(R.id.ivProfileChange);
        etNama = findViewById(R.id.etNamaChange);
        etEmail = findViewById(R.id.etEmailChange);
        etPassword = findViewById(R.id.etPasswordChange);
        etRePassword = findViewById(R.id.etRePasswordChange);
        btnSave = findViewById(R.id.btnSaveChange);
        progressBar = findViewById(R.id.pbChange);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        profileFile = new File(getFilesDir(), "profile.jpg");

        btnBack.setOnClickListener(v -> finish());
        ivPhoto.setOnClickListener(v -> openChooser());
        btnSave.setOnClickListener(v -> saveProfile());

        loadProfileData();
    }

    private void loadProfileData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        firestore.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etNama.setText(doc.getString("nama"));
                        etEmail.setText(doc.getString("email"));
                    }
                });

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long ts = prefs.getLong(PREF_KEY_IMG_TS, -1);

        if (!profileFile.exists()) {
            ivPhoto.setImageResource(R.drawable.userprof);
            return;
        }

        if (ts == -1) {
            ivPhoto.setImageResource(R.drawable.userprof);
            return;
        }

        Glide.with(this)
                .load(profileFile)
                .signature(new ObjectKey(ts))
                .apply(RequestOptions.circleCropTransform())
                .into(ivPhoto);
    }

    private void openChooser() {
        Intent pick = new Intent(Intent.ACTION_PICK);
        pick.setType("image/*");
        startActivityForResult(pick, REQ_PICK_IMAGE);
    }

    private void startCrop(Uri sourceUri) {
        Uri dest = Uri.fromFile(new File(getCacheDir(), "crop_" + System.currentTimeMillis() + ".jpg"));

        UCrop.Options opt = new UCrop.Options();
        opt.setCircleDimmedLayer(true);
        opt.withAspectRatio(1, 1);
        opt.setCompressionQuality(90);

        UCrop.of(sourceUri, dest).withOptions(opt).start(this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK) return;

        if (requestCode == REQ_PICK_IMAGE && data != null) {
            startCrop(data.getData());
        }

        if (requestCode == UCrop.REQUEST_CROP) {
            Uri result = UCrop.getOutput(data);
            if (result != null) {
                selectedImageUri = result;

                Glide.with(this)
                        .load(result)
                        .apply(RequestOptions.circleCropTransform())
                        .into(ivPhoto);

                saveImage(result);
            }
        }
    }

    private void saveImage(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);

            FileOutputStream fos = new FileOutputStream(profileFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            long ts = System.currentTimeMillis();
            profileFile.setLastModified(ts);

            getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(PREF_KEY_IMG_TS, ts)
                    .apply();

        } catch (Exception e) {
            Toast.makeText(this, "Gagal simpan foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String repass = etRePassword.getText().toString().trim();

        if (nama.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Nama & email wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.isEmpty()) {
            if (!pass.equals(repass)) {
                Toast.makeText(this, "Password tidak sama", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(this, "Min 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        boolean emailChanged = !email.equals(user.getEmail());

        if (emailChanged) {
            user.updateEmail(email)
                    .addOnSuccessListener(a -> updatePassword(user, pass, nama, email))
                    .addOnFailureListener(this::handleFail);
        } else {
            updatePassword(user, pass, nama, email);
        }
    }

    private void updatePassword(FirebaseUser user, String pass, String nama, String email) {
        if (pass.isEmpty()) {
            updateFirestore(user, nama, email);
            return;
        }

        user.updatePassword(pass)
                .addOnSuccessListener(a -> updateFirestore(user, nama, email))
                .addOnFailureListener(this::handleFail);
    }

    private void updateFirestore(FirebaseUser user, String nama, String email) {
        firestore.collection("users")
                .document(user.getUid())
                .update("nama", nama, "email", email)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Profil diperbarui", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(this::handleFail);
    }

    private void handleFail(Exception e) {
        if (e instanceof FirebaseAuthRecentLoginRequiredException) {
            Toast.makeText(this, "Harus login ulang", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Gagal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof EditText) hideKeyboard(this);
        }
        return super.dispatchTouchEvent(ev);
    }

    public static void hideKeyboard(Activity a) {
        View view = a.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) a.getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
