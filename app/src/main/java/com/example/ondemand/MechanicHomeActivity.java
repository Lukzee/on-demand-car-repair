package com.example.ondemand;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MechanicHomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvSpec, tvLocation;
    private Switch switchAvailable;
    private FusedLocationProviderClient fusedLocationClient;
    private SharedPreferences prefs;
    private int userId;
    private String specialization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mechanic_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvSpec = findViewById(R.id.tvSpec);
        tvLocation = findViewById(R.id.tvLocation);
        switchAvailable = findViewById(R.id.switchAvailable);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        userId = prefs.getInt("id", 0);
        specialization = prefs.getString("specialization", "-");
        int isAvailable = prefs.getInt("is_available", 0);

        tvWelcome.setText("Welcome, " + prefs.getString("name", "Mechanic"));
        tvSpec.setText("Specialization: " + specialization);
        tvLocation.setText("Location: " + prefs.getString("latitude", "-") + ", " + prefs.getString("longitude", "-"));
        switchAvailable.setChecked(isAvailable == 1);

        findViewById(R.id.btnUpdateLocation).setOnClickListener(v -> updateLocation());
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        switchAvailable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateStatus(isChecked);
        });

        findViewById(R.id.btnRequests).setOnClickListener(v -> {
            startActivity(new Intent(this, MechanicRequestsActivity.class));
        });

        findViewById(R.id.btnProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    private void updateLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 102);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                tvLocation.setText("Location: " + lat + ", " + lng);
                sendLocationToServer(lat, lng);
            } else {
                Toast.makeText(this, "Unable to fetch location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendLocationToServer(double lat, double lng) {
        JSONObject json = new JSONObject();
        try {
            json.put("id", userId);
            json.put("latitude", lat);
            json.put("longitude", lng);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiClient.post("update_location.php", json.toString(), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(MechanicHomeActivity.this, "Network error", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                prefs.edit().putString("latitude", String.valueOf(lat)).apply();
                prefs.edit().putString("longitude", String.valueOf(lng)).apply();
                runOnUiThread(() -> Toast.makeText(MechanicHomeActivity.this, "Location updated", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateStatus(boolean available) {
        JSONObject json = new JSONObject();
        try {
            json.put("mechanic_id", userId);
            json.put("is_available", available ? 1 : 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiClient.post("mechanic_status.php", json.toString(), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(MechanicHomeActivity.this, "Network error", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                prefs.edit().putInt("is_available", available ? 1 : 0).apply();
                runOnUiThread(() -> Toast.makeText(MechanicHomeActivity.this, "Status updated", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void logout() {
        prefs.edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 102 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//            updateLocation();
            Toast.makeText(MechanicHomeActivity.this, "Location ready", Toast.LENGTH_SHORT).show();
        }
    }
}
