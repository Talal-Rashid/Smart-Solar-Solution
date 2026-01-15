package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class VendorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // CRITICAL: Must match the layout with the cards (Dashboard)
        setContentView(R.layout.activity_vendor_dashboard);

        // 1. Setup Welcome Text
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "Partner");
        TextView tvWelcome = findViewById(R.id.tvVendorWelcome);
        if (tvWelcome != null) {
            tvWelcome.setText("Welcome,\n" + email.split("@")[0]);
        }

        // 2. Setup Profile Icon (Top Right)
        View profileIcon = findViewById(R.id.ivVendorProfile);
        if (profileIcon != null) {
            profileIcon.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        }

        // 3. Setup Manage Inventory Card
        View cardInventory = findViewById(R.id.cardManageInventory);
        if (cardInventory != null) {
            cardInventory.setOnClickListener(v ->
                    startActivity(new Intent(this, VendorInventoryActivity.class)));
        }

        // 4. Setup Add Product Card
        View cardAdd = findViewById(R.id.cardAddProduct);
        if (cardAdd != null) {
            cardAdd.setOnClickListener(v ->
                    startActivity(new Intent(this, AddProductActivity.class)));
        }

        // 5. Setup Orders Card
        View cardOrders = findViewById(R.id.cardProductOrders);
        if (cardOrders != null) {
            cardOrders.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminOrderActivity.class)));
        }
    }
}