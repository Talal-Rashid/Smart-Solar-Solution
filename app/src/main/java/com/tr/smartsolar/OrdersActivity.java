package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends BaseActivity { // Use BaseActivity for loader
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<OrderModel> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        recyclerView = findViewById(R.id.recyclerOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(orderList);
        recyclerView.setAdapter(adapter);

        fetchOrders();
    }

    private void fetchOrders() {
        showLoading();
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
        FirebaseFirestore.getInstance().collection("orders")
                .whereEqualTo("userEmail", email)
                .get()
                .addOnSuccessListener(snap -> {
                    orderList.clear();
                    for (DocumentSnapshot doc : snap) {
                        OrderModel o = doc.toObject(OrderModel.class);
                        if (o != null) {
                            o.id = doc.getId(); // Directly assign to public id field
                            orderList.add(o);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    hideLoading();
                })
                .addOnFailureListener(e -> {
                    hideLoading();
                    Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show();
                });
    }

    class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        List<OrderModel> list;
        OrderAdapter(List<OrderModel> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OrderModel order = list.get(position);
            String docId = order.id != null ? order.id : "Unknown";

            String shortId = docId.length() > 6 ? docId.substring(0, 6) : docId;
            holder.id.setText("Order #" + shortId);
            holder.status.setText(order.getStatus());
            holder.tracking.setText(order.getTrackingStatus());

            if ("Delivered".equalsIgnoreCase(order.getStatus())) {
                holder.btnRate.setVisibility(View.VISIBLE);
                holder.btnReport.setVisibility(View.VISIBLE);

                holder.btnRate.setOnClickListener(v -> {
                    Intent intent = new Intent(OrdersActivity.this, RatingActivity.class);
                    intent.putExtra("orderId", docId);
                    startActivity(intent);
                });

                holder.btnReport.setOnClickListener(v -> {
                    Intent intent = new Intent(OrdersActivity.this, ReportIssueActivity.class);
                    intent.putExtra("orderId", docId);
                    intent.putExtra("type", "Issue");
                    startActivity(intent);
                });
            } else {
                holder.btnRate.setVisibility(View.GONE);
                holder.btnReport.setVisibility(View.GONE);
            }
        }

        @Override public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView id, status, tracking;
            Button btnRate, btnReport;
            ViewHolder(View v) {
                super(v);
                id = v.findViewById(R.id.tvOrderId);
                status = v.findViewById(R.id.tvStatus);
                tracking = v.findViewById(R.id.tvTrackingStatus);
                btnRate = v.findViewById(R.id.btnRateOrder);
                btnReport = v.findViewById(R.id.btnReport);
            }
        }
    }
}