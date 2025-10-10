package com.example.ondemand;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MechanicRequestsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArrayList<Mrequest> requestList = new ArrayList<>();
    private MRequestAdapter adapter;
    private SharedPreferences prefs;
    private int mechanicId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mechanic_requests);

        recyclerView = findViewById(R.id.recyclerRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        prefs = getSharedPreferences("MyApp", MODE_PRIVATE);
        mechanicId = prefs.getInt("id", 0);

        adapter = new MRequestAdapter(this, requestList);
        recyclerView.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests() {
        ApiClient.get("mechanic_requests.php?mechanic_id=" + mechanicId, new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> Toast.makeText(MechanicRequestsActivity.this, "Network error", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String res = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            JSONArray arr = obj.getJSONArray("requests");
                            requestList.clear();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject r = arr.getJSONObject(i);
                                requestList.add(new Mrequest(
                                        r.getInt("id"),
                                        r.getString("driver_name"),
                                        r.getString("car_problem"),
                                        r.getString("status")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        });
    }
}
