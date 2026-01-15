package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrderSuccessActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        TextView tvId = findViewById(R.id.tvReceiptId);
        TextView tvAmt = findViewById(R.id.tvReceiptAmount);
        TextView tvAddr = findViewById(R.id.tvReceiptAddress);
        TextView tvMethod = findViewById(R.id.tvReceiptMethod);

        tvId.setText("Order ID: #" + getIntent().getStringExtra("orderId").substring(0, 8).toUpperCase());
        tvAmt.setText("Total Paid: PKR " + String.format("%,.0f", getIntent().getDoubleExtra("amount", 0)));
        tvAddr.setText("Shipping to: " + getIntent().getStringExtra("address"));
        tvMethod.setText("Payment: " + getIntent().getStringExtra("method"));

        findViewById(R.id.btnContinueShopping).setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });
    }
}