package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class VendorActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> vendorProductList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.rvVendorProducts);

        // Defensive check for RecyclerView
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new ProductAdapter(vendorProductList);
            recyclerView.setAdapter(adapter);
        }

        // Add Product Button
        findViewById(R.id.cardAddProduct).setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));

        // Logout Button
        findViewById(R.id.btnVendorLogout).setOnClickListener(v -> {
            getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVendorInventory();
    }

    private void loadVendorInventory() {
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        if (email.isEmpty()) return;

        db.collection("products")
                .whereEqualTo("vendorEmail", email)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    vendorProductList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        // Safe fetching of strings
                        String pName = doc.getString("name") != null ? doc.getString("name") : "Untitled";
                        String pDesc = doc.getString("description") != null ? doc.getString("description") : "";
                        String pImg = doc.getString("imageUrl") != null ? doc.getString("imageUrl") : "";

                        // Safe numeric conversion for 'price'
                        double pPrice = 0.0;
                        Object priceRaw = doc.get("price");

                        if (priceRaw instanceof Number) {
                            pPrice = ((Number) priceRaw).doubleValue();
                        } else if (priceRaw instanceof String) {
                            try {
                                String cleanPrice = priceRaw.toString().replaceAll("[^0-9.]", "");
                                pPrice = Double.parseDouble(cleanPrice);
                            } catch (Exception e) {
                                pPrice = 0.0;
                            }
                        }

                        // Product constructor: (String, String, double, String)
                        Product p = new Product(pName, pDesc, pPrice, pImg);
                        vendorProductList.add(p);
                    }

                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load inventory", Toast.LENGTH_SHORT).show());
    }
}