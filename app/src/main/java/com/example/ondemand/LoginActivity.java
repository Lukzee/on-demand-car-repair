package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;

import android.content.Intent;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLoginSubmit;
    private TextView tvGoRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        int userId = prefs.getInt("id", 0);
        String userRole = prefs.getString("role", null);

        if (userId != 0 && userRole != null) {
            Intent intent;
            if (userRole.equalsIgnoreCase("driver")) {
                intent = new Intent(LoginActivity.this, DriverHomeActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, MechanicHomeActivity.class);
            }
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        btnLoginSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();

            JSONObject json = new JSONObject();
            try {
                json.put("email", email);
                json.put("password", password);
            } catch (Exception e) {
                e.printStackTrace();
            }

            ApiClient.post("login.php", json.toString(), new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Network Error", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String res = response.body().string();
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(res);
                            if (obj.getString("status").equals("success")) {
                                JSONObject user = obj.getJSONObject("user");

                                SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
                                prefs.edit()
                                        .putInt("id", user.getInt("id"))
                                        .putString("name", user.getString("name"))
                                        .putString("email", user.getString("email"))
                                        .putString("phone", user.getString("phone"))
                                        .putString("role", user.getString("role"))
                                        .putString("specialization", user.getString("specialization"))
                                        .putString("latitude", user.getString("latitude"))
                                        .putString("longitude", user.getString("longitude"))
                                        .putInt("is_available", user.getInt("is_available"))
                                        .apply();

                                String role = user.getString("role");
                                if (role.equals("driver")) {
                                    startActivity(new Intent(LoginActivity.this, DriverHomeActivity.class));
                                } else {
                                    startActivity(new Intent(LoginActivity.this, MechanicHomeActivity.class));
                                }
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                }
            });
        });

        tvGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
}
