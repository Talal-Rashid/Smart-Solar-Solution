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
    // --- MENU LOGIC STARTS HERE ---

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profile) {
            // Open the Profile Activity
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }

        if (id == R.id.action_about) {
            // Show a simple dialog about the FYP
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Smart Solar Solution")
                    .setMessage("Final Year Project\nDeveloped by Talal Rashid\nVersion 1.0")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }

        if (id == R.id.action_logout) {
            // 1. Clear session (if using SharedPreferences/Firebase Auth)
            // 2. Go back to Login
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            // These flags clear the "Back Stack" so the user can't press Back to get in again
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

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