package com.example.ondemand;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import android.view.*;
import android.widget.*;

import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MRequestAdapter extends RecyclerView.Adapter<MRequestAdapter.ViewHolder> {
    private final Context ctx;
    private final ArrayList<Mrequest> list;

    public MRequestAdapter(Context ctx, ArrayList<Mrequest> list) {
        this.ctx = ctx;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_mechanic_request, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Mrequest r = list.get(pos);
        h.tvDriverName.setText("Driver: " + r.getDriverName());
        h.tvProblem.setText("Problem: " + r.getProblem());
        h.tvStatus.setText("Status: " + r.getStatus());

        if (!r.getStatus().equalsIgnoreCase("pending")) {
            h.btnAccept.setVisibility(View.GONE);
            h.btnReject.setVisibility(View.GONE);
        }

        h.btnAccept.setOnClickListener(v -> updateStatus(r.getId(), "accepted", pos));
        h.btnReject.setOnClickListener(v -> updateStatus(r.getId(), "rejected", pos));

        h.btnDetails.setOnClickListener(v -> {
            Intent i = new Intent(ctx, RequestDetailsActivity.class);
            i.putExtra("request_id", r.getId());
            ctx.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDriverName, tvProblem, tvStatus;
        Button btnAccept, btnReject, btnDetails;
        ViewHolder(@NonNull View v) {
            super(v);
            tvDriverName = v.findViewById(R.id.tvDriverName);
            tvProblem = v.findViewById(R.id.tvProblem);
            tvStatus = v.findViewById(R.id.tvStatus);
            btnAccept = v.findViewById(R.id.btnAccept);
            btnReject = v.findViewById(R.id.btnReject);
            btnDetails = v.findViewById(R.id.btnDetails);
        }
    }

    private void updateStatus(int requestId, String status, int position) {
        try {
            JSONObject json = new JSONObject();
            json.put("request_id", requestId);
            json.put("status", status);

            ApiClient.post("update_request.php", json.toString(), new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    ((AppCompatActivity) ctx).runOnUiThread(() ->
                            Toast.makeText(ctx, "Network error", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    ((AppCompatActivity) ctx).runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(response.body().string());
                            if (obj.getString("status").equals("success")) {
                                list.get(position).setStatus(status);
                                notifyItemChanged(position);
                                Toast.makeText(ctx, "Request " + status, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(ctx, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
