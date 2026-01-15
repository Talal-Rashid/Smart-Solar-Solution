package com.tr.smartsolar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class TechnicianActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TechTaskAdapter adapter;
    private List<OrderModel> taskList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerTechTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TechTaskAdapter(taskList);
        recyclerView.setAdapter(adapter);

        fetchAssignedTasks();
    }

    private void fetchAssignedTasks() {
        String techEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        // REWRITE: Querying for jobs assigned to this tech that are NOT yet delivered
        db.collection("orders")
                .whereEqualTo("assignedTechEmail", techEmail)
                .get()
                .addOnSuccessListener(snap -> {
                    taskList.clear();
                    for (DocumentSnapshot doc : snap) {
                        OrderModel task = doc.toObject(OrderModel.class);
                        if (task != null) {
                            task.setDocumentId(doc.getId());
                            // Only show if not delivered to keep the list clean
                            if (!"Delivered".equalsIgnoreCase(task.getStatus())) {
                                taskList.add(task);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error fetching tasks: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    class TechTaskAdapter extends RecyclerView.Adapter<TechTaskAdapter.ViewHolder> {
        List<OrderModel> list;
        TechTaskAdapter(List<OrderModel> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tech_task, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OrderModel task = list.get(position);

            holder.customerInfo.setText("Customer: " + task.getUserEmail());
            holder.address.setText("Address: " + task.getAddress());
            holder.status.setText("Current Status: " + task.getStatus());

            // THE FINAL ACTION: Marking the job as completed
            holder.btnComplete.setOnClickListener(v -> {
                db.collection("orders").document(task.getDocumentId())
                        .update(
                                "status", "Delivered",
                                "trackingStatus", "Installation Completed & System Handed Over"
                        )
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(TechnicianActivity.this, "Job Completed! User can now rate you.", Toast.LENGTH_LONG).show();
                            fetchAssignedTasks(); // Refresh to remove the completed job from view
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(TechnicianActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show());
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView customerInfo, address, status;
            Button btnComplete;
            ViewHolder(View v) {
                super(v);
                customerInfo = v.findViewById(R.id.tvCustomerInfo);
                address = v.findViewById(R.id.tvTechTaskAddress);
                status = v.findViewById(R.id.tvTechTaskStatus);
                btnComplete = v.findViewById(R.id.btnCompleteTask);
            }
        }
    }
}