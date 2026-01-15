package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends BaseActivity {

    private CardView cardCalculator, cardShop, cardServices, cardOrders, cardHeroSystem;
    private Button btnBuildOwn, btnPreBuilt;
    private TextView tvUsername;
    private ImageButton btnCart;
    private View cardConsultation, cardKnowledgeBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Initialize Views
        cardCalculator = findViewById(R.id.cardCalculator);
        cardShop = findViewById(R.id.cardShop);
        cardServices = findViewById(R.id.cardServices);
        cardOrders = findViewById(R.id.cardOrders);
        cardHeroSystem = findViewById(R.id.cardHeroSystem);
        cardConsultation = findViewById(R.id.cardConsultation);
        cardKnowledgeBase = findViewById(R.id.cardKnowledgeBase);
        btnBuildOwn = findViewById(R.id.btnBuildOwn);
        btnPreBuilt = findViewById(R.id.btnPreBuilt);
        tvUsername = findViewById(R.id.tvUsername);
        btnCart = findViewById(R.id.btnCart);

        // 2. Set Username
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "Solar User");
        tvUsername.setText(email.split("@")[0]);

        // 3. Navigation Listeners
        if (btnCart != null) btnCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        cardCalculator.setOnClickListener(v -> startActivity(new Intent(this, CalculatorActivity.class)));

        // FIX: Added CATEGORY_FILTER to Browse Products
        cardShop.setOnClickListener(v -> {
            Intent intent = new Intent(this, ShopActivity.class);
            intent.putExtra("CATEGORY_FILTER", "All");
            startActivity(intent);
        });

        cardServices.setOnClickListener(v -> startActivity(new Intent(this, ServicesActivity.class)));
        cardOrders.setOnClickListener(v -> startActivity(new Intent(this, OrdersActivity.class)));

        if (cardConsultation != null) {
            cardConsultation.setOnClickListener(v -> {
                Intent intent = new Intent(this, ReportIssueActivity.class);
                intent.putExtra("type", "Consultation");
                intent.putExtra("orderId", "N/A");
                startActivity(intent);
            });
        }

        // Knowledge Base
        if (cardKnowledgeBase != null) {
            cardKnowledgeBase.setOnClickListener(v -> {
                // Double check this file is named KnowledgeBaseActivity.java
                startActivity(new Intent(this, KnowledgeBaseActivity.class));
            });
        }

        // Hero Card Logic
        btnBuildOwn.setOnClickListener(v -> startActivity(new Intent(this, SystemBuilderActivity.class)));

        // FIX: Pre-Built System Logic
        btnPreBuilt.setOnClickListener(v -> {
            Intent intent = new Intent(this, ShopActivity.class);
            intent.putExtra("CATEGORY_FILTER", "Bundles");
            startActivity(intent);
        });

        checkMaintenanceReminders(email);
        playEntranceAnimations();
    }

    private void checkMaintenanceReminders(String email) {
        FirebaseFirestore.getInstance().collection("orders")
                .whereEqualTo("userEmail", email)
                .whereEqualTo("status", "Delivered")
                .get()
                .addOnSuccessListener(snap -> {
                    for (DocumentSnapshot doc : snap) {
                        long timestamp = doc.getLong("timestamp") != null ? doc.getLong("timestamp") : 0;
                        long diff = System.currentTimeMillis() - timestamp;
                        if (diff > 15552000000L) { // 6 Months
                            showReminderDialog("Cleaning Reminder", "Your panels haven't been cleaned in 6 months.");
                            break;
                        }
                    }
                });
    }

    private void showReminderDialog(String title, String msg) {
        new AlertDialog.Builder(this)
                .setTitle(title).setMessage(msg)
                .setPositiveButton("Book Service", (d, w) -> startActivity(new Intent(this, ServicesActivity.class)))
                .setNegativeButton("Dismiss", null).show();
    }

    private void playEntranceAnimations() {
        playEntranceAnimation(cardHeroSystem, 100);
        playEntranceAnimation(cardCalculator, 200);
        playEntranceAnimation(cardShop, 300);
        playEntranceAnimation(cardServices, 400);
        playEntranceAnimation(cardOrders, 500);
    }

    private void playEntranceAnimation(View view, int delay) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setTranslationY(100f);
        view.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(delay).start();
    }
}