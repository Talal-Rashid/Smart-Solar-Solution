package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class CartActivity extends BaseActivity { // Using BaseActivity for the loader

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartList = new ArrayList<>();
    private TextView tvTotal;
    private double grandTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // 1. Initialize Views
        tvTotal = findViewById(R.id.tvTotalAmount); // Ensure this matches your XML
        recyclerView = findViewById(R.id.recyclerCart); // Ensure you changed ListView to RecyclerView in XML
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. Setup Adapter with Delete Logic
        adapter = new CartAdapter(cartList, itemId -> removeItemFromFirestore(itemId));
        recyclerView.setAdapter(adapter);

        // 3. Checkout Button
        findViewById(R.id.btnProceedCheckout).setOnClickListener(v -> {
            if (grandTotal > 0) {
                Intent intent = new Intent(this, CheckoutActivity.class);
                intent.putExtra("TOTAL_AMOUNT", grandTotal);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Back Button
        View btnBack = findViewById(R.id.btnBackFromCart);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        fetchCartData();
    }

    private void fetchCartData() {
        showLoading();
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        // We use addSnapshotListener so the Total updates automatically if items are deleted
        FirebaseFirestore.getInstance().collection("cart")
                .whereEqualTo("userEmail", email)
                .addSnapshotListener((value, error) -> {
                    hideLoading();
                    if (error != null) return;

                    if (value != null) {
                        cartList.clear();
                        grandTotal = 0;
                        for (DocumentSnapshot doc : value) {
                            CartItem item = doc.toObject(CartItem.class);
                            if (item != null) {
                                item.setId(doc.getId());
                                cartList.add(item);
                                grandTotal += item.getPrice();
                            }
                        }
                        adapter.notifyDataSetChanged();
                        tvTotal.setText("Total Payable: PKR " + String.format("%,.0f", grandTotal));
                    }
                });
    }

    private void removeItemFromFirestore(String docId) {
        // No need to call showLoading() here as snapshot listener handles the UI refresh
        FirebaseFirestore.getInstance().collection("cart").document(docId).delete()
                .addOnFailureListener(e -> Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show());
    }
}