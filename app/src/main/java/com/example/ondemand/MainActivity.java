package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;

import android.content.Intent;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
            int userId = prefs.getInt("id", 0);
            String role = prefs.getString("role", null);

            Intent intent;

            if (userId != 0 && role != null) {
                if (role.equalsIgnoreCase("driver")) {
                    intent = new Intent(MainActivity.this, DriverHomeActivity.class);
                } else {
                    intent = new Intent(MainActivity.this, MechanicHomeActivity.class);
                }
            } else {
                intent = new Intent(MainActivity.this, WelcomeActivity.class);
            }

            startActivity(intent);
            finish();
        }, 3000); // 3 sec splash
    }
}
