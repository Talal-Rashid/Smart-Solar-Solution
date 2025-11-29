package com.example.myapplication;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Get data passed from ShopActivity
        String name = getIntent().getStringExtra("name");
        String price = getIntent().getStringExtra("price");
        String desc = getIntent().getStringExtra("desc");

        ((TextView)findViewById(R.id.tvDetailName)).setText(name);
        ((TextView)findViewById(R.id.tvDetailPrice)).setText(price);
        ((TextView)findViewById(R.id.tvDetailDesc)).setText(desc);

        findViewById(R.id.btnDetailBuy).setOnClickListener(v ->
                Toast.makeText(this, "Added to Order List", Toast.LENGTH_SHORT).show()
        );
    }
}