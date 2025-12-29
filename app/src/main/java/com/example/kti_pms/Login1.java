package com.example.kti_pms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class Login1 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login1);

        // ambil button dari XML
        Button btnGetStarted = findViewById(R.id.btn_get_started);

        // ketika button diklik
        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // intent ke Login2
                Intent intent = new Intent(Login1.this, Login2.class);
                startActivity(intent);
            }
        });
    }
}
