package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminOrderActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<OrderModel> orderList = new ArrayList<>();
    private List<String> techNames = new ArrayList<>();
    private List<String> techEmails = new ArrayList<>();
    private FirebaseFirestore db;
    private String carryTechEmail, carryTechName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        db = FirebaseFirestore.getInstance();

        // 1. Retrieve carry-over data from Technician Management
        carryTechEmail = getIntent().getStringExtra("assignToTechEmail");
        carryTechName = getIntent().getStringExtra("assignToTechName");

        if (carryTechEmail != null) {
            Toast.makeText(this, "Assigning to: " + carryTechName, Toast.LENGTH_LONG).show();
        }

        // 2. Setup UI
        recyclerView = findViewById(R.id.recyclerAdminOrders);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new OrderAdapter(orderList);
            recyclerView.setAdapter(adapter);
        }

        fetchTechnicians();
        fetchOrders();
    }

    private void fetchTechnicians() {
        db.collection("pending_users")
                .whereEqualTo("type", "Technician")
                .whereEqualTo("status", "approved").get()
                .addOnSuccessListener(snap -> {
                    techNames.clear(); techEmails.clear();
                    techNames.add("Select Technician"); techEmails.add("");
                    for (DocumentSnapshot doc : snap) {
                        techNames.add(doc.getString("firstName") + " " + (doc.getString("lastName") != null ? doc.getString("lastName") : ""));
                        techEmails.add(doc.getString("email"));
                    }
                });
    }

    private void fetchOrders() {
        showLoading();
        String filter = getIntent().getStringExtra("filter");
        com.google.firebase.firestore.Query query = db.collection("orders")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING);

        if ("warehouse".equals(filter)) {
            query = db.collection("orders")
                    .whereEqualTo("status", "Arrived at Warehouse")
                    .whereEqualTo("isCustomSystem", true);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            orderList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                OrderModel model = doc.toObject(OrderModel.class);
                if (model != null) {
                    model.id = doc.getId();
                    orderList.add(model);
                }
            }
            if (adapter != null) adapter.notifyDataSetChanged();
            hideLoading();
        }).addOnFailureListener(e -> hideLoading());
    }

    private void updateOrderStatus(OrderModel order, String nextStatus, String trackingMsg) {
        showLoading();
        Map<String, Object> update = new HashMap<>();
        update.put("status", nextStatus);
        update.put("trackingStatus", trackingMsg);

        db.collection("orders").document(order.id)
                .update(update)
                .addOnSuccessListener(aVoid -> {
                    if (nextStatus.equalsIgnoreCase("Confirmed") || nextStatus.equalsIgnoreCase("Arrived at Warehouse")) {
                        subtractInventory(order);
                    }
                    fetchOrders();
                }).addOnFailureListener(e -> hideLoading());
    }

    private void subtractInventory(OrderModel order) {
        List<String> items = order.getItemNames();
        if (items == null) return;
        for (String itemName : items) {
            db.collection("products").whereEqualTo("name", itemName).get()
                    .addOnSuccessListener(snap -> {
                        for (DocumentSnapshot doc : snap) {
                            doc.getReference().update("stockCount", FieldValue.increment(-1));
                        }
                    });
        }
    }

    private void assignTechnicianToOrder(String orderId, String techEmail, String techName) {
        showLoading();
        Map<String, Object> update = new HashMap<>();
        update.put("assignedTechEmail", techEmail);
        update.put("assignedTechName", techName);
        update.put("status", "Technician Assigned");
        update.put("trackingStatus", "Technician " + techName + " is preparing installation");

        db.collection("orders").document(orderId)
                .update(update)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Technician assigned", Toast.LENGTH_SHORT).show();
                    fetchOrders();
                }).addOnFailureListener(e -> hideLoading());
    }

    class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        private List<OrderModel> list;
        public OrderAdapter(List<OrderModel> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OrderModel order = list.get(position);
            holder.email.setText(order.getUserEmail());
            holder.status.setText("Status: " + order.getStatus());

            boolean isCustom = order.isCustomSystem();

            // Logic for Technician Assignment
            if (order.getStatus().equals("Arrived at Warehouse")) {
                holder.layoutAssign.setVisibility(View.VISIBLE);

                // If a tech was "carried over" from the previous screen
                if (carryTechEmail != null) {
                    holder.btnAssign.setText("Assign to " + carryTechName);
                    holder.btnAssign.setOnClickListener(v -> {
                        assignTechnicianToOrder(order.id, carryTechEmail, carryTechName);
                        carryTechEmail = null; // Clear after use
                        carryTechName = null;
                    });
                } else {
                    holder.btnAssign.setText("Assign Tech");
                    holder.spinnerTech.setAdapter(new ArrayAdapter<>(AdminOrderActivity.this, android.R.layout.simple_spinner_item, techNames));
                    holder.btnAssign.setOnClickListener(v -> {
                        int idx = holder.spinnerTech.getSelectedItemPosition();
                        if (idx > 0) assignTechnicianToOrder(order.id, techEmails.get(idx), techNames.get(idx));
                    });
                }
            } else {
                holder.layoutAssign.setVisibility(View.GONE);
            }

            // Status Update Logic
            holder.btnMarkComplete.setOnClickListener(v -> {
                String current = order.getStatus();
                if (current.equalsIgnoreCase("Pending")) {
                    updateOrderStatus(order, "Confirmed", "Order verified by admin");
                } else if (current.equalsIgnoreCase("Confirmed") && isCustom) {
                    updateOrderStatus(order, "Arrived at Warehouse", "Consolidated at Hub");
                } else {
                    updateOrderStatus(order, "Delivered", "Installation Complete");
                }
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView email, status;
            Button btnMarkComplete, btnAssign;
            Spinner spinnerTech;
            LinearLayout layoutAssign;

            public ViewHolder(View itemView) {
                super(itemView);
                email = itemView.findViewById(R.id.tvEmail);
                status = itemView.findViewById(R.id.tvStatus);
                btnMarkComplete = itemView.findViewById(R.id.btnMarkComplete);
                btnAssign = itemView.findViewById(R.id.btnAssignTech);
                spinnerTech = itemView.findViewById(R.id.spinnerTechSelection);
                layoutAssign = itemView.findViewById(R.id.layoutAssignTech);
            }
        }
    }
}