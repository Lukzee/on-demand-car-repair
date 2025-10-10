package com.example.ondemand;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.io.IOException;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
    private List<Drequest> list;
    private Context ctx;

    public RequestAdapter(List<Drequest> list, Context ctx) {
        this.list = list;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_driver_request, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Drequest r = list.get(position);
        holder.mechanicName.setText("Mechanic: " + r.mechanicName);
        holder.problem.setText("Problem: " + r.problem);
        holder.status.setText("Status: " + r.status);

        // Hide cancel button if not pending
        if (!r.status.equalsIgnoreCase("pending")) {
            holder.cancel.setVisibility(View.GONE);
        } else {
            holder.cancel.setVisibility(View.VISIBLE);
        }

        holder.viewDetails.setOnClickListener(v -> {
            Intent i = new Intent(ctx, RequestDetailsActivity.class);
            i.putExtra("request_id", r.id);
            ctx.startActivity(i);
        });

        holder.cancel.setOnClickListener(v -> cancelRequest(r.id, position));
    }

    private void cancelRequest(int requestId, int position) {
        ApiClient.get("cancel_request.php?request_id=" + requestId, new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                ((AppCompatActivity) ctx).runOnUiThread(() ->
                        Toast.makeText(ctx, "Network error", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String res = response.body().string();
                ((AppCompatActivity) ctx).runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);
                        if (obj.getString("status").equals("success")) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(ctx, "Request cancelled", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(ctx, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView mechanicName, problem, status;
        Button viewDetails, cancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            mechanicName = itemView.findViewById(R.id.tvMechanicName);
            problem = itemView.findViewById(R.id.tvProblem);
            status = itemView.findViewById(R.id.tvStatus);
            viewDetails = itemView.findViewById(R.id.btnViewDetails);
            cancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
