package com.example.ondemand;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class DriverHomeActivity extends AppCompatActivity {
    private Spinner spCarFilter;
    private Button btnFindMechanic, btnMyBookings;
    private ImageButton btnLogout, btnProfile;
    private RecyclerView recyclerMechanics;

    private FusedLocationProviderClient fusedLocationClient;
    private MapView mapView;
    private double currentLat, currentLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_driver_home);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        spCarFilter = findViewById(R.id.spCarFilter);
        btnFindMechanic = findViewById(R.id.btnFindMechanic);
        recyclerMechanics = findViewById(R.id.recyclerMechanics);
        btnMyBookings = findViewById(R.id.btnMyBookings);
        btnLogout = findViewById(R.id.btnLogout);
        btnProfile = findViewById(R.id.btnProfile);
        mapView = findViewById(R.id.driverMap);

        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);

        recyclerMechanics.setLayoutManager(new LinearLayoutManager(this));

        String[] carTypes = {"All", "Toyota", "Honda", "BMW", "Mercedes"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, carTypes);
        spCarFilter.setAdapter(adapter);

        btnFindMechanic.setOnClickListener(v -> getNearbyMechanics());
        btnMyBookings.setOnClickListener(v -> startActivity(new Intent(this, DriverRequestsActivity.class)));
        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
            prefs.edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        getCurrentLocation();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();

                GeoPoint myPoint = new GeoPoint(currentLat, currentLng);
                mapView.getController().setCenter(myPoint);

                Marker myMarker = new Marker(mapView);
                myMarker.setPosition(myPoint);
                myMarker.setTitle("You are here");
                mapView.getOverlays().add(myMarker);
                mapView.invalidate();
            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getNearbyMechanics() {
        String specialization = spCarFilter.getSelectedItem().toString();
        ApiClient.get("available_mechanics.php?lat=" + currentLat + "&lng=" + currentLng + "&specialization=" + specialization, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(DriverHomeActivity.this, "Network error", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String res = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            JSONArray arr = obj.getJSONArray("mechanics");
                            List<Mechanic> list = new ArrayList<>();
                            mapView.getOverlays().clear();

                            // Show current location again
                            GeoPoint myPoint = new GeoPoint(currentLat, currentLng);
                            Marker myMarker = new Marker(mapView);
                            myMarker.setPosition(myPoint);
                            myMarker.setTitle("You are here");
                            mapView.getOverlays().add(myMarker);

                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject m = arr.getJSONObject(i);
                                Mechanic mech = new Mechanic(
                                        m.getInt("id"),
                                        m.getString("name"),
                                        m.getString("phone"),
                                        m.getString("specialization"),
                                        m.getDouble("latitude"),
                                        m.getDouble("longitude"),
                                        m.getDouble("distance")
                                );
                                list.add(mech);

                                Marker mechMarker = new Marker(mapView);
                                mechMarker.setPosition(new GeoPoint(mech.latitude, mech.longitude));
                                mechMarker.setTitle(mech.name + " - " + mech.specialization);
                                mapView.getOverlays().add(mechMarker);
                            }

                            recyclerMechanics.setAdapter(new MechanicAdapter(list, DriverHomeActivity.this));
                            mapView.invalidate();
                        } else {
                            Toast.makeText(DriverHomeActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show();
        }
    }
}
