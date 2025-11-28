package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HomeActivity extends AppCompatActivity {

    private CardView cardCalculator, cardShop, cardServices, cardOrders;
    private TextView tvUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize Views
        cardCalculator = findViewById(R.id.cardCalculator);
        cardShop = findViewById(R.id.cardShop);
        cardServices = findViewById(R.id.cardServices);
        cardOrders = findViewById(R.id.cardOrders);
        tvUsername = findViewById(R.id.tvUsername);

        // TODO: Later we can fetch the real name from Firestore
        // tvUsername.setText("Welcome, " + name);

        // --- CLICK LISTENERS ---

        // 1. Solar Calculator (Feature #4)
        cardCalculator.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, CalculatorActivity.class));
        });

        // 2. Shop (Feature #2) - NOW ACTIVE
        cardShop.setOnClickListener(v -> {
            // OLD CODE: Toast.makeText(this, "Product Shop Coming Soon!", ...

            // NEW CODE: Open the Shop
            startActivity(new Intent(HomeActivity.this, ShopActivity.class));
        });

        // 3. Services (Feature #3)
        cardServices.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ServicesActivity.class));
        });

        // 4. Orders / Requests History (Feature #5) - NOW ACTIVE
        cardOrders.setOnClickListener(v -> {
            // Remove the old Toast line
            // Toast.makeText(this, "Order History Coming Soon!", ...

            // Add this to open the new list
            startActivity(new Intent(HomeActivity.this, OrdersActivity.class));
        });
    }
}