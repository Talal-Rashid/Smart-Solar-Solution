package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RatingActivity extends AppCompatActivity {
    private String orderId;
    private LinearLayout itemsContainer;
    private FirebaseFirestore db;
    private Map<String, Float> ratingsMap = new HashMap<>();
    private View loadingOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        db = FirebaseFirestore.getInstance();
        orderId = getIntent().getStringExtra("orderId");
        itemsContainer = findViewById(R.id.ratingItemsContainer);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        if (orderId == null || orderId.isEmpty()) {
            Toast.makeText(this, "Order ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        addRatingRow("Installation Service", "Technician_Service");
        fetchOrderItems();

        findViewById(R.id.btnSubmitAllRatings).setOnClickListener(v -> submitRatings());
    }

    private void fetchOrderItems() {
        loadingOverlay.setVisibility(View.VISIBLE);
        db.collection("cart").whereEqualTo("orderId", orderId).get()
                .addOnSuccessListener(snap -> {
                    for (var doc : snap) {
                        String pName = doc.getString("productName");
                        if (pName != null) addRatingRow("Product: " + pName, pName);
                    }
                    loadingOverlay.setVisibility(View.GONE);
                }).addOnFailureListener(e -> loadingOverlay.setVisibility(View.GONE));
    }

    private void addRatingRow(String label, String targetKey) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(0xFFFFFFFF);
        tv.setPadding(10, 20, 10, 10);

        RatingBar rb = new RatingBar(this, null, android.R.attr.ratingBarStyleSmall);
        rb.setNumStars(5);
        rb.setStepSize(1.0f);
        rb.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> ratingsMap.put(targetKey, rating));

        itemsContainer.addView(tv);
        itemsContainer.addView(rb);
    }

    private void submitRatings() {
        if (ratingsMap.isEmpty()) {
            Toast.makeText(this, "Please provide at least one rating", Toast.LENGTH_SHORT).show();
            return;
        }

        loadingOverlay.setVisibility(View.VISIBLE);
        String userEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        for (Map.Entry<String, Float> entry : ratingsMap.entrySet()) {
            Map<String, Object> review = new HashMap<>();
            review.put("targetName", entry.getKey());
            review.put("rating", entry.getValue());
            review.put("userEmail", userEmail);
            review.put("orderId", orderId);
            review.put("timestamp", System.currentTimeMillis());

            db.collection("reviews").add(review);
        }

        Toast.makeText(this, "Ratings submitted!", Toast.LENGTH_SHORT).show();
        finish();
    }
}