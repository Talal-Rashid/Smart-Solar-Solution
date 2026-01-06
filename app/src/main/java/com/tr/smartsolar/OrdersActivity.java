package com.tr.smartsolar;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private List<ServiceRequest> requestList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders); // We need to create this layout next

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        requestList = new ArrayList<>();
        adapter = new RequestAdapter(requestList);
        recyclerView.setAdapter(adapter);

        fetchMyRequests();
    }

    private void fetchMyRequests() {
        // 1. Get email from SharedPreferences instead of FirebaseAuth
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = prefs.getString("email", null);

        if (userEmail != null) {
            // Use the email found in SharedPreferences
            db.collection("service_requests")
                    .whereEqualTo("email", userEmail)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        requestList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            ServiceRequest req = doc.toObject(ServiceRequest.class);
                            requestList.add(req);
                        }
                        adapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            // This will now only show if SharedPreferences is empty
            Toast.makeText(this, "Please log in to view orders.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- INNER ADAPTER ---
    class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {
        private List<ServiceRequest> list;
        public RequestAdapter(List<ServiceRequest> list) { this.list = list; }

        @NonNull
        @Override
        public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
            return new RequestViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
            // 1. Entrance Animation (The "Heart" Logic)
            holder.itemView.setAlpha(0f);
            holder.itemView.setTranslationY(50f);
            holder.itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setStartDelay(position * 60L)
                    .start();

            // 2. Data Binding
            ServiceRequest req = list.get(position);
            holder.type.setText(req.getServiceType());
            holder.date.setText("Requested: " + req.getDate());
            holder.address.setText(req.getAddress());

            // Set status in uppercase to match the modern badge style
            String statusText = req.getStatus() != null ? req.getStatus().toUpperCase() : "PENDING";
            holder.status.setText(statusText);

            // 3. Modern Color Coding (Badge Style)
            if ("Approved".equalsIgnoreCase(req.getStatus()) || "Completed".equalsIgnoreCase(req.getStatus())) {
                // High-contrast Green Badge for success
                holder.status.getBackground().setTint(Color.parseColor("#2E7D32"));
                holder.status.setTextColor(Color.WHITE);
            } else {
                // Brand Solar Yellow for Pending/Processing
                holder.status.getBackground().setTint(Color.parseColor("#F5A327"));
                holder.status.setTextColor(Color.parseColor("#00035B")); // Dark Navy text for readability
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        class RequestViewHolder extends RecyclerView.ViewHolder {
            TextView type, date, address, status;
            public RequestViewHolder(@NonNull View itemView) {
                super(itemView);
                type = itemView.findViewById(R.id.tvServiceType);
                date = itemView.findViewById(R.id.tvDate);
                address = itemView.findViewById(R.id.tvAddress);
                status = itemView.findViewById(R.id.tvStatus);
            }
        }
    }
}