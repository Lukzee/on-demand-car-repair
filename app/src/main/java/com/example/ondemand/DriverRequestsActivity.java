package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public class DriverRequestsActivity extends AppCompatActivity {
    private RecyclerView recyclerRequests;
    private int driverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_requests);

        recyclerRequests = findViewById(R.id.recyclerRequests);
        recyclerRequests.setLayoutManager(new LinearLayoutManager(this));

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        driverId = prefs.getInt("id", 0);

        loadRequests();
    }

    private void loadRequests() {
        ApiClient.get("driver_requests.php?driver_id=" + driverId, new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(DriverRequestsActivity.this, "Network error", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String res = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            JSONArray arr = obj.getJSONArray("requests");
                            List<Drequest> list = new ArrayList<>();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject r = arr.getJSONObject(i);
                                list.add(new Drequest(
                                        r.getInt("id"),
                                        r.getString("mechanic_name"),
                                        r.getString("car_problem"),
                                        r.getString("status")
                                ));
                            }
                            recyclerRequests.setAdapter(new RequestAdapter(list, DriverRequestsActivity.this));
                        } else {
                            Toast.makeText(DriverRequestsActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        });
    }
}
