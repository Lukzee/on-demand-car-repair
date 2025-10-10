package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;

import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        int userId = prefs.getInt("id", 0);
        String role = prefs.getString("role", null);

        if (userId != 0 && role != null) {
            Intent intent;
            if (role.equalsIgnoreCase("driver")) {
                intent = new Intent(WelcomeActivity.this, DriverHomeActivity.class);
            } else {
                intent = new Intent(WelcomeActivity.this, MechanicHomeActivity.class);
            }
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);

        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, LoginActivity.class));
        });
    }
}
