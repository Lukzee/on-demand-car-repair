package com.example.ondemand;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MechanicAdapter extends RecyclerView.Adapter<MechanicAdapter.ViewHolder> {
    private List<Mechanic> list;
    private Context ctx;
    private int driverId; // get from session or shared pref later

    public MechanicAdapter(List<Mechanic> list, Context ctx) {
        this.list = list;
        this.ctx = ctx;
        SharedPreferences prefs = ctx.getSharedPreferences("MyApp", Context.MODE_PRIVATE);
        this.driverId = prefs.getInt("id", 0);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_mechanic, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Mechanic m = list.get(position);
        holder.name.setText(m.name);
        holder.specialization.setText("Specialist: " + m.specialization);
        holder.distance.setText(String.format("%.2f km away", m.distance));

        // Call Mechanic
        holder.callBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_DIAL);
            i.setData(Uri.parse("tel:" + m.phone));
            ctx.startActivity(i);
        });

        // Book Mechanic
        holder.bookBtn.setOnClickListener(v -> showBookingDialog(m));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // Booking Dialog
    private void showBookingDialog(Mechanic mechanic) {
        View dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_create_request, null);
        EditText etProblem = dialogView.findViewById(R.id.etProblem);
        Button btnSend = dialogView.findViewById(R.id.btnSendRequest);

        AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setView(dialogView)
                .create();

        btnSend.setOnClickListener(v -> {
            String problem = etProblem.getText().toString().trim();
            if (problem.isEmpty()) {
                Toast.makeText(ctx, "Please describe the problem", Toast.LENGTH_SHORT).show();
                return;
            }

            sendBookingRequest(mechanic.id, problem, dialog);
        });

        dialog.show();
    }

    // API call for booking
    private void sendBookingRequest(int mechanicId, String problem, AlertDialog dialog) {
        JSONObject json = new JSONObject();
        try {
            json.put("driver_id", driverId);
            json.put("mechanic_id", mechanicId);
            json.put("car_problem", problem);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiClient.post("create_request.php", json.toString(), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                ((DriverHomeActivity) ctx).runOnUiThread(() ->
                        Toast.makeText(ctx, "Network error", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String res = response.body().string();
                ((DriverHomeActivity) ctx).runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            Toast.makeText(ctx, "Request sent successfully!", Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                        } else {
                            Toast.makeText(ctx, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, specialization, distance;
        Button callBtn, bookBtn;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvMechanicName);
            specialization = itemView.findViewById(R.id.tvMechanicSpecialization);
            distance = itemView.findViewById(R.id.tvMechanicDistance);
            callBtn = itemView.findViewById(R.id.btnCall);
            bookBtn = itemView.findViewById(R.id.btnBook);
        }
    }
}
