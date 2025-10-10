package com.example.ondemand;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RequestDetailsActivity extends AppCompatActivity {

    TextView tvMechanicName, tvMechanicPhone, tvDriverName, tvDriverPhone, tvProblem, tvStatus;
    Button btnCall;
    int requestId;
    String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_details);

        tvMechanicName = findViewById(R.id.tvMechanicName);
        tvMechanicPhone = findViewById(R.id.tvMechanicPhone);
        tvDriverName = findViewById(R.id.tvDriverName);
        tvDriverPhone = findViewById(R.id.tvDriverPhone);
        tvProblem = findViewById(R.id.tvProblem);
        tvStatus = findViewById(R.id.tvStatus);
        btnCall = findViewById(R.id.btnCallMechanic);

        // get user role from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        userRole = prefs.getString("role", "driver");

        // change button text dynamically
        if (userRole.equalsIgnoreCase("driver")) {
            btnCall.setText("Call Mechanic");
        } else {
            btnCall.setText("Call Driver");
        }

        requestId = getIntent().getIntExtra("request_id", 0);
        if (requestId == 0) {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadRequestDetails();

        btnCall.setOnClickListener(v -> {
            String phone;
            if (userRole.equalsIgnoreCase("driver")) {
                phone = tvMechanicPhone.getText().toString().replace("Phone: ", "").trim();
            } else {
                phone = tvDriverPhone.getText().toString().replace("Phone: ", "").trim();
            }

            if (phone.isEmpty()) {
                Toast.makeText(this, "No phone number available", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            startActivity(intent);
        });
    }

    private void loadRequestDetails() {
        ApiClient.get("request_details.php?request_id=" + requestId, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(RequestDetailsActivity.this, "Network error", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String res = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            JSONObject req = obj.getJSONObject("request");

                            tvMechanicName.setText("Mechanic: " + req.getString("mechanic_name"));
                            tvMechanicPhone.setText("Phone: " + req.getString("mechanic_phone"));
                            tvDriverName.setText("Driver: " + req.getString("driver_name"));
                            tvDriverPhone.setText("Phone: " + req.getString("driver_phone"));
                            tvProblem.setText("Problem: " + req.getString("car_problem"));
                            tvStatus.setText("Status: " + req.getString("status"));
                        } else {
                            Toast.makeText(RequestDetailsActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });
    }
}
