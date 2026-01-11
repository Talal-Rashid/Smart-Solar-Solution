package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_product_detail);

        // 1. Get data passed from ShopActivity
        String name = getIntent().getStringExtra("name");
        String price = getIntent().getStringExtra("price");
        String desc = getIntent().getStringExtra("desc");
        String imageUrl = getIntent().getStringExtra("imageUrl");

        // 2. Bind Views (Using IDs from your XML)
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        ImageView ivProduct = findViewById(R.id.imgDetail); // ID matched to XML
        Button btnBuy = findViewById(R.id.btnDetailBuy);
        View contentContainer = findViewById(R.id.detailContentContainer);

        // 3. Set Data & Load Image via Glide
        tvName.setText(name != null ? name : "Product Name");
        tvPrice.setText(price != null ? price : "PKR 0");
        tvDesc.setText(desc != null ? desc : "No description available.");

        Glide.with(this)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(ivProduct);

        // 4. Entrance Animation
        if (contentContainer != null) {
            contentContainer.setAlpha(0f);
            contentContainer.setTranslationY(100f);
            contentContainer.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(800)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        btnBuy.setOnClickListener(v ->
                Toast.makeText(this, name + " added to Order List", Toast.LENGTH_SHORT).show()
        );
    }
}