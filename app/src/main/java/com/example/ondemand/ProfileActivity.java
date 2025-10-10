package com.example.ondemand;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvRole;
    private SharedPreferences prefs;
    private int userId;
    private String role, specialization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvRole = findViewById(R.id.tvRole);
        Button btnEdit = findViewById(R.id.btnEditProfile);

        prefs = getSharedPreferences("MyApp", MODE_PRIVATE);

        userId = prefs.getInt("id", 0);
        role = prefs.getString("role", "");
        specialization = prefs.getString("specialization", "");

        // Load profile data from SharedPreferences
        tvName.setText(prefs.getString("name", "N/A"));
        tvEmail.setText(prefs.getString("email", "N/A"));
        tvPhone.setText(prefs.getString("phone", "N/A"));
        tvRole.setText(role.equalsIgnoreCase("mechanic")
                ? "Mechanic (" + specialization + ")"
                : "Driver");

        // Edit profile dialog
        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void showEditDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        android.view.View view = inflater.inflate(R.layout.dialog_edit_profile, null);

        EditText etName = view.findViewById(R.id.etName);
        EditText etPhone = view.findViewById(R.id.etPhone);
        Spinner spSpecialization = view.findViewById(R.id.spSpecialization);

        etName.setText(tvName.getText().toString());
        etPhone.setText(tvPhone.getText().toString());

        // Setup dropdown for specialization
        String[] carTypes = {"Toyota", "Honda", "Mercedes", "BMW", "Peugeot"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, carTypes);
        spSpecialization.setAdapter(adapter);

        // Preselect mechanic specialization
        if (role.equalsIgnoreCase("mechanic")) {
            int index = java.util.Arrays.asList(carTypes).indexOf(specialization);
            if (index >= 0) spSpecialization.setSelection(index);
        } else {
            spSpecialization.setVisibility(android.view.View.GONE);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            Button btn = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
            btn.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String spec = role.equals("mechanic") ? spSpecialization.getSelectedItem().toString() : "";

                if (name.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
                    return;
                }

                updateProfile(name, phone, spec, dialog);
            });
        });

        dialog.show();
    }

    private void updateProfile(String name, String phone, String spec, AlertDialog dialog) {
        try {
            JSONObject json = new JSONObject();
            json.put("id", userId);
            json.put("name", name);
            json.put("phone", phone);
            json.put("specialization", role.equals("mechanic") ? spec : JSONObject.NULL);

            ApiClient.post("update_profile.php", json.toString(), new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> Toast.makeText(ProfileActivity.this, "Network error", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(response.body().string());
                            if (obj.getString("status").equals("success")) {
                                // Update UI + SharedPreferences
                                SharedPreferences.Editor editor = prefs.edit();
                                editor.putString("name", name);
                                editor.putString("phone", phone);
                                if (role.equals("mechanic"))
                                    editor.putString("specialization", spec);
                                editor.apply();

                                tvName.setText(name);
                                tvPhone.setText(phone);
                                if (role.equals("mechanic"))
                                    tvRole.setText("Mechanic (" + spec + ")");

                                Toast.makeText(ProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            } else {
                                Toast.makeText(ProfileActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
