package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ProductDetailActivity extends AppCompatActivity {

    private String name, category, installGuide, description, imageUrl, brand;
    private Object rawPrice;
    private Map<String, String> specs;
    private TextView tvContent, tvTabTitle, tvPrice, tvName, tvDetailBrand, tvRating;
    private ImageView ivProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // 1. Initialize Views
        name = getIntent().getStringExtra("name");
        tvContent = findViewById(R.id.tvDynamicContent);
        tvTabTitle = findViewById(R.id.tvTabTitle);
        tvName = findViewById(R.id.tvDetailName);
        tvPrice = findViewById(R.id.tvDetailPrice);
        ivProduct = findViewById(R.id.imgDetail);
        tvDetailBrand = findViewById(R.id.tvDetailBrand);
        tvRating = findViewById(R.id.tvProductRating); // Make sure this ID exists in your XML

        // 2. Fetch Full Product Data from Firestore
        fetchProductData();

        // 3. Tab Listeners
        findViewById(R.id.btnTabDesc).setOnClickListener(v -> updateTab("DESCRIPTION", description));
        findViewById(R.id.btnTabSpecs).setOnClickListener(v -> showSpecsTab());
        findViewById(R.id.btnTabInstall).setOnClickListener(v -> updateTab("INSTALLATION GUIDE", installGuide));

        // 4. Comparison Listener
        findViewById(R.id.btnDetailCompare).setOnClickListener(v -> {
            Intent intent = new Intent(this, ComparisonSelectorActivity.class);
            intent.putExtra("category", category);
            intent.putExtra("prod1_name", name);
            startActivity(intent);
        });

        // 5. Buying/Cart Listener
        findViewById(R.id.btnDetailBuy).setOnClickListener(v -> addToCart());
    }

    private void fetchProductData() {
        FirebaseFirestore.getInstance().collection("products")
                .whereEqualTo("name", name).limit(1).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);

                        brand = doc.getString("brand");
                        category = doc.getString("category");
                        description = doc.getString("description");
                        installGuide = doc.getString("installationGuide");
                        imageUrl = doc.getString("imageUrl");
                        rawPrice = doc.get("price");
                        specs = (Map<String, String>) doc.get("specsMap");

                        // UI Setup
                        tvName.setText(name);
                        tvContent.setText(description);
                        tvPrice.setText("PKR " + rawPrice);

                        if (tvDetailBrand != null) {
                            tvDetailBrand.setText(brand != null ? brand.toUpperCase() : "GENERIC BRAND");
                        }

                        Glide.with(this)
                                .load(imageUrl)
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(ivProduct);

                        // --- NEW: FETCH RATING AFTER DATA IS LOADED ---
                        fetchProductRating(name);
                    }
                });
    }

    private void fetchProductRating(String productName) {
        FirebaseFirestore.getInstance().collection("reviews")
                .whereEqualTo("targetName", productName)
                .get()
                .addOnSuccessListener(snap -> {
                    double total = 0;
                    int count = snap.size();
                    for (DocumentSnapshot doc : snap) {
                        Double r = doc.getDouble("rating");
                        if (r != null) total += r;
                    }

                    if (count > 0) {
                        float avg = (float) (total / count);
                        RatingBar rb = findViewById(R.id.tvProductRatingStars);
                        TextView tvText = findViewById(R.id.tvProductRatingText);

                        rb.setRating(avg); // Set the stars visually
                        tvText.setText(String.format("%.1f (%d Reviews)", avg, count));
                    }
                });
    }

    private void showSpecsTab() {
        StringBuilder sb = new StringBuilder();
        if (specs != null && !specs.isEmpty()) {
            for (Map.Entry<String, String> entry : specs.entrySet()) {
                sb.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }
        updateTab("TECHNICAL SPECIFICATIONS", sb.toString());
    }

    private void updateTab(String title, String content) {
        tvTabTitle.setText(title);
        tvContent.setText(content != null && !content.isEmpty() ? content : "Not provided by vendor.");
    }

    private void addToCart() {
        String userEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
        if (userEmail.isEmpty()) {
            Toast.makeText(this, "Please login to add items to cart", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> cartItem = new HashMap<>();
        cartItem.put("userEmail", userEmail);
        cartItem.put("productName", name);
        cartPriceUpdate(cartItem);
        cartItem.put("imageUrl", imageUrl);
        cartItem.put("brand", brand);
        cartItem.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("cart").add(cartItem)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Added to Cart!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, CartActivity.class));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to add: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void cartPriceUpdate(Map<String, Object> item) {
        if (rawPrice instanceof Number) {
            item.put("price", ((Number) rawPrice).doubleValue());
        } else {
            try {
                String cleanPrice = rawPrice.toString().replaceAll("[^0-9.]", "");
                item.put("price", Double.parseDouble(cleanPrice));
            } catch (Exception e) {
                item.put("price", 0.0);
            }
        }
    }
}