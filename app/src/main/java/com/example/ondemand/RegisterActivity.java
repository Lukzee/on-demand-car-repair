package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.widget.*;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegisterActivity extends AppCompatActivity {
    private EditText etName, etEmail, etPhone, etPassword;
    private RadioGroup roleGroup;
    private Spinner spCarType;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        int userId = prefs.getInt("id", 0);
        String userRole = prefs.getString("role", null);

        if (userId != 0 && userRole != null) {
            Intent intent;
            if (userRole.equalsIgnoreCase("driver")) {
                intent = new Intent(RegisterActivity.this, DriverHomeActivity.class);
            } else {
                intent = new Intent(RegisterActivity.this, MechanicHomeActivity.class);
            }
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        roleGroup = findViewById(R.id.roleGroup);
        spCarType = findViewById(R.id.spCarType);
        btnRegister = findViewById(R.id.btnRegister);

        // Sample car specialization list
        String[] carTypes = {"Toyota", "Honda", "Mercedes", "BMW", "Peugeot"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, carTypes);
        spCarType.setAdapter(adapter);

        // Show spinner only if mechanic selected
        roleGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbMechanic) {
                spCarType.setVisibility(Spinner.VISIBLE);
            } else {
                spCarType.setVisibility(Spinner.GONE);
            }
        });

        btnRegister.setOnClickListener(v -> {
            int selectedRoleId = roleGroup.getCheckedRadioButtonId();
            RadioButton rbRole = findViewById(selectedRoleId);
            String role = rbRole.getText().toString();
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String phone = etPhone.getText().toString();
            String password = etPassword.getText().toString();
            String specialization = spCarType.getSelectedItem().toString();

            JSONObject json = new JSONObject();
            try {
                json.put("name", name);
                json.put("email", email);
                json.put("phone", phone);
                json.put("password", password);
                json.put("role", role.toLowerCase());
                json.put("specialization", specialization);
            } catch (Exception e) {
                e.printStackTrace();
            }

            ApiClient.post("register.php", json.toString(), new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(RegisterActivity.this, "Network Error", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String res = response.body().string();
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(res);
                            if (obj.getString("status").equals("success")) {
                                Toast.makeText(RegisterActivity.this, "Registered!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                finish();
                            } else {
                                Toast.makeText(RegisterActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                }
            });
        });
    }
}
