package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force Light Mode for consistent Glassmorphism appearance
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_product_detail);

        // 1. Get data passed from ShopActivity
        String name = getIntent().getStringExtra("name");
        String price = getIntent().getStringExtra("price");
        String desc = getIntent().getStringExtra("desc");

        // 2. Bind and set text
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        Button btnBuy = findViewById(R.id.btnDetailBuy);

        tvName.setText(name != null ? name : "Product Name");
        tvPrice.setText(price != null ? price : "PKR 0");
        tvDesc.setText(desc != null ? desc : "No description available.");

        // 3. Heart of the Project: Entrance Animation
        // We target the container that holds the text and button
        View contentContainer = (View) tvName.getParent();
        contentContainer.setAlpha(0f);
        contentContainer.setTranslationY(100f);

        contentContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 4. Action Listener
        btnBuy.setOnClickListener(v ->
                Toast.makeText(this, name + " added to Order List", Toast.LENGTH_SHORT).show()
        );
    }
}