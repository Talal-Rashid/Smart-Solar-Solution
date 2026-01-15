package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AdminActivity extends BaseActivity { // Changed to BaseActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // 1. Existing Features
        findViewById(R.id.cardApproveUsers).setOnClickListener(v ->
                startActivity(new Intent(this, UserApprovalActivity.class)));

        findViewById(R.id.cardAdminOrders).setOnClickListener(v ->
                startActivity(new Intent(this, AdminOrderActivity.class)));

        findViewById(R.id.cardWarehouseHub).setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminOrderActivity.class);
            intent.putExtra("filter", "warehouse");
            startActivity(intent);
        });

        findViewById(R.id.cardManageTechnicians).setOnClickListener(v ->
                startActivity(new Intent(this, TechnicianManagementActivity.class)));

        // 2. NEW: Knowledge Base Management
        findViewById(R.id.cardManageKnowledge).setOnClickListener(v -> {
            // Admin can view/add articles here
            startActivity(new Intent(this, KnowledgeBaseActivity.class));
        });

        // 3. NEW: Broadcast Notification (Promotions/Updates)
        findViewById(R.id.cardBroadcast).setOnClickListener(v -> showBroadcastDialog());
    }

    private void showBroadcastDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_broadcast, null);
        EditText etTitle = view.findViewById(R.id.etBroadcastTitle);
        EditText etMsg = view.findViewById(R.id.etBroadcastMsg);

        new AlertDialog.Builder(this)
                .setTitle("Global Broadcast")
                .setView(view)
                .setPositiveButton("Send", (d, w) -> {
                    String title = etTitle.getText().toString();
                    String msg = etMsg.getText().toString();
                    if (!title.isEmpty() && !msg.isEmpty()) sendGlobalNotification(title, msg);
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void sendGlobalNotification(String title, String msg) {
        showLoading();
        Map<String, Object> note = new HashMap<>();
        note.put("title", title);
        note.put("message", msg);
        note.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("notifications").add(note)
                .addOnSuccessListener(ref -> {
                    hideLoading();
                    Toast.makeText(this, "Broadcast Sent to all Users!", Toast.LENGTH_SHORT).show();
                }).addOnFailureListener(e -> hideLoading());
    }
}