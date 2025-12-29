package com.example.kti_pms;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class Splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo = findViewById(R.id.imgLogo);

        // Load animasi blur → fade in
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.splash_blur_in);
        imgLogo.startAnimation(anim);

        // Delay 2 detik → pindah ke MainActivity
        new Handler().postDelayed(() -> {
            startActivity(new Intent(Splash.this, Login1.class));
            finish();
        }, 3000);
    }
}
