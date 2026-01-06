package com.tr.smartsolar;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminOrderAdapter adapter;
    private List<ServiceRequestModel> orderList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerAdminOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        adapter = new AdminOrderAdapter(orderList);
        recyclerView.setAdapter(adapter);

        fetchAllRequests();
    }

    private void fetchAllRequests() {
        // Fetch EVERYTHING (Pending and Completed)
        db.collection("service_requests")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    orderList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        // We manually map it to keep the ID for updates
                        ServiceRequestModel model = doc.toObject(ServiceRequestModel.class);
                        model.docId = doc.getId(); // Save the ID so we can update it later
                        orderList.add(model);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error fetching orders", Toast.LENGTH_SHORT).show());
    }

    // --- INNER CLASS: MODEL (Extends your existing ServiceRequest to add ID) ---
    // Make sure your ServiceRequest class has getters/setters/empty constructor!
    public static class ServiceRequestModel extends ServiceRequest {
        String docId; // We need this to update the specific document
        public ServiceRequestModel() {} // Required for Firestore
    }

    // --- INNER CLASS: ADAPTER ---
    class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {
        private List<ServiceRequestModel> list;
        public AdminOrderAdapter(List<ServiceRequestModel> list) { this.list = list; }

        @NonNull
        @Override
        public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
            return new OrderViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
            ServiceRequestModel req = list.get(position);

            holder.type.setText(req.getServiceType());
            holder.email.setText(req.getEmail() != null ? req.getEmail() : "Unknown User"); // Add getEmail() to ServiceRequest if missing
            holder.details.setText("Date: " + req.getDate() + " | " + req.getAddress());
            holder.status.setText(req.getStatus());

            // Handle Completed State
            if ("Completed".equalsIgnoreCase(req.getStatus())) {
                holder.status.setTextColor(Color.parseColor("#2E7D32")); // Green
                holder.btnComplete.setVisibility(View.GONE); // Hide button if already done
            } else {
                holder.status.setTextColor(Color.parseColor("#F57C00")); // Orange
                holder.btnComplete.setVisibility(View.VISIBLE);
            }

            // BUTTON ACTION
            holder.btnComplete.setOnClickListener(v -> {
                db.collection("service_requests").document(req.docId)
                        .update("status", "Completed")
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(AdminOrderActivity.this, "Order Completed!", Toast.LENGTH_SHORT).show();
                            req.setStatus("Completed"); // This uses the public setter method// Update local list instantly
                            notifyItemChanged(position);

                            // OPTIONAL: Send Email here (copy GMailSender code from AdminActivity if you want)
                        });
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class OrderViewHolder extends RecyclerView.ViewHolder {
            TextView type, email, details, status;
            Button btnComplete;
            public OrderViewHolder(@NonNull View itemView) {
                super(itemView);
                type = itemView.findViewById(R.id.tvServiceType);
                email = itemView.findViewById(R.id.tvEmail);
                details = itemView.findViewById(R.id.tvDetails);
                status = itemView.findViewById(R.id.tvStatus);
                btnComplete = itemView.findViewById(R.id.btnMarkComplete);
            }
        }
    }
}