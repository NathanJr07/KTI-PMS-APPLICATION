package com.example.kti_pms;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login2 extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterNow;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    // Admin lokal (tidak pakai Firebase)
    private static final String ADMIN_EMAIL = "admin1@gmail.com";
    private static final String ADMIN_PASS = "adminkti1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login2);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegisterNow = findViewById(R.id.tv_register_now);

        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegisterNow.setOnClickListener(v ->
                startActivity(new Intent(Login2.this, Registrasi.class)));
    }

    // ----------------------------------------------------
    // PROSES LOGIN
    // ----------------------------------------------------
    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Email dan password harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // ----------------------------------------------------
        // CEK ADMIN DULU (langsung masuk MainActivity)
        // ----------------------------------------------------
        if (email.equals(ADMIN_EMAIL) && pass.equals(ADMIN_PASS)) {

            Toast.makeText(this, "Login admin berhasil!", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(Login2.this, MainActivity.class);
            i.putExtra("role", "admin");
            i.putExtra("email", ADMIN_EMAIL);
            startActivity(i);
            finish();
            return;
        }

        // ----------------------------------------------------
        // Jika bukan admin → login firebase user
        // ----------------------------------------------------
        loginUserFirebase(email, pass);
    }

    // ----------------------------------------------------
    // LOGIN USER MENGGUNAKAN FIREBASE
    // ----------------------------------------------------
    private void loginUserFirebase(String email, String pass) {

        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {

                    String userId = auth.getCurrentUser().getUid();

                    db.collection("users")
                            .document(userId)
                            .get()
                            .addOnSuccessListener(doc -> {

                                if (!doc.exists()) {
                                    Toast.makeText(this, "Data user tidak ditemukan!", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                String role = doc.getString("role");

                                if (role == null) role = "user";

                                Intent i = new Intent(Login2.this, MainActivity.class);
                                i.putExtra("role", role);
                                i.putExtra("email", email);
                                startActivity(i);
                                finish();

                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Gagal memuat data user!", Toast.LENGTH_SHORT).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Email atau password salah!", Toast.LENGTH_SHORT).show();
                });
    }

    // ----------------------------------------------------
    // SELESAI – Fitur Hide Keyboard
    // ----------------------------------------------------
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof EditText) {
                hideKeyboard(this);
                v.clearFocus();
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
