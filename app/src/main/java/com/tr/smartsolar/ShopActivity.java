package com.tr.smartsolar;

import android.os.Bundle;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> masterList = new ArrayList<>();
    private List<Product> displayList = new ArrayList<>();
    private FirebaseFirestore db;
    private Map<Product, String> productCategoryMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProductAdapter(displayList, product -> {
            Toast.makeText(this, "Added to cart: " + product.getName(), Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(adapter);

        setupCategoryChips();
        fetchProducts();
    }

    private void setupCategoryChips() {
        findViewById(R.id.catAll).setOnClickListener(v -> filterByCategory("All"));
        findViewById(R.id.catPanels).setOnClickListener(v -> filterByCategory("Panels"));
        findViewById(R.id.catInverters).setOnClickListener(v -> filterByCategory("Inverters"));
        findViewById(R.id.catBatteries).setOnClickListener(v -> filterByCategory("Batteries"));
        findViewById(R.id.catStands).setOnClickListener(v -> filterByCategory("Stands"));
        findViewById(R.id.catAcc).setOnClickListener(v -> filterByCategory("Accessories"));
    }

    private void fetchProducts() {
        showLoading();
        // Get the filter passed from HomeActivity
        String intentFilter = getIntent().getStringExtra("CATEGORY_FILTER");
        final String activeFilter = (intentFilter != null) ? intentFilter : "All";

        db.collection("products").get().addOnSuccessListener(snap -> {
            masterList.clear();
            productCategoryMap.clear();
            for (DocumentSnapshot doc : snap) {
                Product p = doc.toObject(Product.class);
                if (p != null) {
                    masterList.add(p);
                    String cat = doc.getString("category");
                    productCategoryMap.put(p, cat != null ? cat : "All");
                }
            }
            // Use the filter from the intent instead of hardcoded "All"
            filterByCategory(activeFilter);
            hideLoading();
        }).addOnFailureListener(e -> hideLoading());
    }

    private void filterByCategory(String category) {
        displayList.clear();
        for (Product p : masterList) {
            String pCat = productCategoryMap.get(p);
            if (category.equals("All") || (pCat != null && pCat.equalsIgnoreCase(category))) {
                displayList.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }
}