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

public class VendorInventoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> vendorProductList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_inventory);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.rvVendorProducts);

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            // Vendors don't need the 'Add to Cart' click listener, so we pass null
            adapter = new ProductAdapter(vendorProductList, null);
            recyclerView.setAdapter(adapter);
        }

        // Add Product Navigation
        View btnAdd = findViewById(R.id.cardAddProduct);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v ->
                    startActivity(new Intent(this, AddProductActivity.class)));
        }

        // Logout Logic
        View btnLogout = findViewById(R.id.btnVendorLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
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
                        // Using your new Product constructor (String, String, double, String)
                        String pName = doc.getString("name") != null ? doc.getString("name") : "Untitled";
                        String pDesc = doc.getString("description") != null ? doc.getString("description") : "";
                        String pImg = doc.getString("imageUrl") != null ? doc.getString("imageUrl") : "";

                        // Price safety logic
                        double pPrice = 0.0;
                        Object priceRaw = doc.get("price");
                        if (priceRaw instanceof Number) {
                            pPrice = ((Number) priceRaw).doubleValue();
                        } else if (priceRaw instanceof String) {
                            try {
                                String cleanPrice = priceRaw.toString().replaceAll("[^0-9.]", "");
                                pPrice = Double.parseDouble(cleanPrice);
                            } catch (Exception e) { pPrice = 0.0; }
                        }

                        Product p = new Product(pName, pDesc, pPrice, pImg);
                        vendorProductList.add(p);
                    }
                    if (adapter != null) adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load inventory", Toast.LENGTH_SHORT).show());
    }
}