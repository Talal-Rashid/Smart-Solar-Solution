package com.tr.smartsolar;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class ShopActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force Light Mode for consistent UI
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_shop);

        db = FirebaseFirestore.getInstance();

        // 1. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productList = new ArrayList<>();

        // 2. Initialize the Standalone Adapter
        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);

        // 3. Category Chip Listeners
        findViewById(R.id.catAll).setOnClickListener(v -> fetchProducts("All"));
        findViewById(R.id.catPanels).setOnClickListener(v -> fetchProducts("Panels"));
        findViewById(R.id.catInverters).setOnClickListener(v -> fetchProducts("Inverters"));
        findViewById(R.id.catBatteries).setOnClickListener(v -> fetchProducts("Batteries"));
        findViewById(R.id.catAcc).setOnClickListener(v -> fetchProducts("Accessories"));

        // 4. Initial Load
        fetchProducts("All");
    }

    private void fetchProducts(String category) {
        Query query;
        if (category.equals("All")) {
            query = db.collection("products");
        } else {
            query = db.collection("products").whereEqualTo("category", category);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            productList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {

                // Safely fetch String fields
                String pName = doc.getString("name") != null ? doc.getString("name") : "Untitled";
                String pDesc = doc.getString("description") != null ? doc.getString("description") : "";
                String pImg = doc.getString("imageUrl") != null ? doc.getString("imageUrl") : "";

                // --- NUMERIC PRICE LOGIC ---
                double pPrice = 0.0;
                Object priceRaw = doc.get("price");

                if (priceRaw != null) {
                    if (priceRaw instanceof Number) {
                        // Case 1: Already a number in Firestore
                        pPrice = ((Number) priceRaw).doubleValue();
                    } else if (priceRaw instanceof String) {
                        // Case 2: It's a string (e.g. "5000" or "PKR 5000")
                        try {
                            // Strip "PKR" and spaces, then parse
                            String cleanPrice = priceRaw.toString().replaceAll("[^0-9.]", "");
                            pPrice = Double.parseDouble(cleanPrice);
                        } catch (Exception e) {
                            pPrice = 0.0;
                        }
                    }
                }

                // Create Product object with the numeric price
                Product p = new Product(pName, pDesc, pPrice, pImg);
                productList.add(p);
            }

            // Notify adapter to refresh the list on screen
            adapter.notifyDataSetChanged();

            if (productList.isEmpty()) {
                Toast.makeText(this, "No products found in " + category, Toast.LENGTH_SHORT).show();
            }

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error fetching data: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}