package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ReceiptUploadActivity extends AppCompatActivity {

    private double totalAmount;
    private String shippingAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt_upload);

        // Get data passed from Checkout
        totalAmount = getIntent().getDoubleExtra("total", 0);
        shippingAddress = getIntent().getStringExtra("address");

        EditText etReceiptUrl = findViewById(R.id.etReceiptUrl);

        findViewById(R.id.btnSubmitReceipt).setOnClickListener(v -> {
            String url = etReceiptUrl.getText().toString().trim();
            if (url.isEmpty()) {
                Toast.makeText(this, "Please paste receipt link", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = getIntent().getStringExtra("type");
            String userEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

            if ("service".equals(type)) {
                submitServiceWithReceipt(url, userEmail);
            } else {
                submitProductOrderWithReceipt(url, userEmail);
            }
        });
    }

    private void submitServiceWithReceipt(String url, String email) {
        Map<String, Object> service = new HashMap<>();
        service.put("serviceType", getIntent().getStringExtra("serviceType"));
        service.put("date", getIntent().getStringExtra("date"));
        service.put("address", getIntent().getStringExtra("address"));
        service.put("notes", getIntent().getStringExtra("notes"));
        service.put("userEmail", email);
        service.put("paymentMethod", "Bank Transfer");
        service.put("receiptUrl", url);
        service.put("status", "Awaiting Verification");
        service.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("service_requests").add(service)
                .addOnSuccessListener(ref -> {
                    // Pass to Success screen with service details
                    goToSuccessScreen(ref.getId(), 0.0, "Service Request", "Bank Transfer");
                });
    }

    private void submitProductOrderWithReceipt(String url, String email) {
        Map<String, Object> order = new HashMap<>();
        order.put("userEmail", email);
        order.put("address", shippingAddress);
        order.put("amount", totalAmount);
        order.put("paymentMethod", "Bank Transfer");
        order.put("receiptUrl", url);
        order.put("status", "Awaiting Verification");
        order.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("orders").add(order)
                .addOnSuccessListener(ref -> clearCartAndFinish(email, ref.getId()));
    }

    private void clearCartAndFinish(String email, String orderId) {
        FirebaseFirestore.getInstance().collection("cart")
                .whereEqualTo("userEmail", email).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (var doc : queryDocumentSnapshots) doc.getReference().delete();

                    // Redirect to the professional receipt screen
                    goToSuccessScreen(orderId, totalAmount, shippingAddress, "Bank Transfer");
                });
    }

    private void goToSuccessScreen(String id, double amount, String address, String method) {
        Intent intent = new Intent(this, OrderSuccessActivity.class);
        intent.putExtra("orderId", id);
        intent.putExtra("amount", amount);
        intent.putExtra("address", address);
        intent.putExtra("method", method);
        startActivity(intent);
        finish();
    }
}