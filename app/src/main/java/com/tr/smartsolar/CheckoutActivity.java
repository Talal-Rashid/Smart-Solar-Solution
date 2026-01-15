package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {
    private RadioGroup rgPayment;
    private EditText etAddress;
    private double total;
    private String WAREHOUSE_ADDRESS = "SmartSolar Warehouse, Hub Plot 12, Karachi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        total = getIntent().getDoubleExtra("total", 0);
        rgPayment = findViewById(R.id.rgPayment);
        etAddress = findViewById(R.id.etShippingAddress);

        findViewById(R.id.btnPlaceOrder).setOnClickListener(v -> finalizeOrder());
    }

    private void finalizeOrder() {
        String userAddress = etAddress.getText().toString().trim();
        if (userAddress.isEmpty()) return;

        boolean isCustomSystem = getIntent().getBooleanExtra("isCustomSystem", false);
        String userEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        // 1. Create Main Order for User Tracking
        Map<String, Object> order = new HashMap<>();
        order.put("userEmail", userEmail);
        order.put("amount", total);
        order.put("status", "Order Placed");
        // Status logic for User
        order.put("trackingStatus", isCustomSystem ? "Awaiting components at Warehouse" : "Processing by Vendor");
        order.put("isCustomSystem", isCustomSystem);

        FirebaseFirestore.getInstance().collection("orders").add(order)
                .addOnSuccessListener(ref -> {
                    // 2. Route to Vendors
                    routeToVendors(ref.getId(), isCustomSystem, userAddress);
                    clearCartAndFinish(userEmail, ref.getId(), userAddress);
                });
    }

    private void routeToVendors(String orderId, boolean isCustom, String userAddress) {
        // If custom, vendor sees Warehouse Address. If not, vendor sees User Address.
        String shippingDestination = isCustom ? WAREHOUSE_ADDRESS : userAddress;

        // In a real scenario, you'd loop through cart items here
        Map<String, Object> vendorTask = new HashMap<>();
        vendorTask.put("mainOrderId", orderId);
        vendorTask.put("shipTo", shippingDestination);
        vendorTask.put("status", "Order Received");

        FirebaseFirestore.getInstance().collection("vendor_tasks").add(vendorTask);
    }

    private void clearCartAndFinish(String email, String orderId, String address) {
        FirebaseFirestore.getInstance().collection("cart")
                .whereEqualTo("userEmail", email).get()
                .addOnSuccessListener(snap -> {
                    for (var doc : snap) doc.getReference().delete();
                    Intent intent = new Intent(this, OrderSuccessActivity.class);
                    intent.putExtra("orderId", orderId);
                    intent.putExtra("amount", total);
                    intent.putExtra("address", address);
                    startActivity(intent);
                    finish();
                });
    }
}