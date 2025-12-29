package com.example.kti_pms;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Map;

public class Registrasi extends AppCompatActivity {

    private static final String TAG = "Registrasi";

    private EditText etNama, etEmail, etPassword, etRePassword;
    private Button btnRegister;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrasi);

        // init firebase
        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // bind views (IDs sesuai xml)
        etNama = findViewById(R.id.et_nama);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etRePassword = findViewById(R.id.et_repassword);
        btnRegister = findViewById(R.id.btn_register);

        ImageView btnBack = findViewById(R.id.btn_back_registrasi);
        btnBack.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String repass = etRePassword.getText().toString().trim();

        // validation
        if (nama.isEmpty() || email.isEmpty() || pass.isEmpty() || repass.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pass.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pass.equals(repass)) {
            Toast.makeText(this, "Password tidak cocok!", Toast.LENGTH_SHORT).show();
            return;
        }

        // create auth account
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // auth success - double check user not null
                        FirebaseUser user = auth.getCurrentUser();
                        if (user == null) {
                            Log.e(TAG, "Auth sukses tapi currentUser null");
                            Toast.makeText(this, "Terjadi kesalahan auth. Coba lagi.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String userId = user.getUid();

                        Map<String, Object> userData = new HashMap<>();
                        userData.put("nama", nama);
                        userData.put("email", email);
                        userData.put("role", "user");

                        // write to Firestore
                        firestore.collection("users")
                                .document(userId)
                                .set(userData)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show();
                                    // optional: langsung ke MainActivity or back to login
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Firestore gagal: ", e);
                                    // give more descriptive message when permission denied
                                    if (e instanceof FirebaseFirestoreException) {
                                        FirebaseFirestoreException ffe = (FirebaseFirestoreException) e;
                                        if (ffe.getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                            Toast.makeText(this, "Gagal menyimpan data: izin ditolak. Cek Firestore Rules.", Toast.LENGTH_LONG).show();
                                        } else {
                                            Toast.makeText(this, "Gagal menyimpan data user: " + ffe.getMessage(), Toast.LENGTH_LONG).show();
                                        }
                                    } else {
                                        Toast.makeText(this, "Gagal menyimpan data user: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                });

                    } else {
                        // handle createUser errors clearly
                        Exception ex = task.getException();
                        Log.e(TAG, "Registrasi gagal: ", ex);

                        if (ex instanceof FirebaseAuthUserCollisionException) {
                            Toast.makeText(this, "Email sudah terdaftar. Silakan login atau gunakan email lain.", Toast.LENGTH_LONG).show();
                        } else if (ex != null) {
                            Toast.makeText(this, "Registrasi gagal: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Registrasi gagal: Unknown error", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // hide keyboard (sama seperti sebelumnya)
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof EditText) {
                int[] coords = new int[2];
                v.getLocationOnScreen(coords);

                float x = ev.getRawX() + v.getLeft() - coords[0];
                float y = ev.getRawY() + v.getTop() - coords[1];

                if (x < v.getLeft() || x > v.getRight()
                        || y < v.getTop() || y > v.getBottom()) {

                    hideKeyboard(this);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);

            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }
}
