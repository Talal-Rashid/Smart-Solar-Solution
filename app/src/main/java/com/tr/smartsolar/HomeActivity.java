package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HomeActivity extends AppCompatActivity {

    private CardView cardCalculator, cardShop, cardServices, cardOrders;
    private TextView tvUsername;

    // --- MENU LOGIC ---
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }

        if (id == R.id.action_about) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Smart Solar Solution")
                    .setMessage("Final Year Project\nDeveloped by Talal Rashid\nVersion 1.0")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }

        if (id == R.id.action_logout) {
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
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
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_home);

        // Initialize Views
        cardCalculator = findViewById(R.id.cardCalculator);
        cardShop = findViewById(R.id.cardShop);
        cardServices = findViewById(R.id.cardServices);
        cardOrders = findViewById(R.id.cardOrders);
        tvUsername = findViewById(R.id.tvUsername);

        // --- START ENTRANCE ANIMATIONS ---
        // We delay each card slightly to create a "staggered" ripple effect
        playEntranceAnimation(cardCalculator, 100);
        playEntranceAnimation(cardShop, 200);
        playEntranceAnimation(cardServices, 300);
        playEntranceAnimation(cardOrders, 400);

        // --- CLICK LISTENERS ---

        cardCalculator.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, CalculatorActivity.class));
        });

        cardShop.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ShopActivity.class));
        });

        cardServices.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ServicesActivity.class));
        });

        cardOrders.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, OrdersActivity.class));
        });
    }

    /**
     * Creates a smooth slide-up and fade-in effect for dashboard tiles.
     * @param view The CardView to animate
     * @param delay Delay in milliseconds before starting
     */
    private void playEntranceAnimation(View view, int delay) {
        view.setAlpha(0f);                // Start invisible
        view.setTranslationY(100f);       // Start 100 pixels below position

        view.animate()
                .alpha(1f)                // Fade in to full opacity
                .translationY(0f)         // Slide up to original position
                .setDuration(600)         // Duration of 0.6 seconds
                .setStartDelay(delay)     // Stagger the start time
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }
}