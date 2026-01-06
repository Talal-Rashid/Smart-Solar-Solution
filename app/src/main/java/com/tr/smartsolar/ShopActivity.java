package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ShopActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productList = new ArrayList<>();
        loadDummyData();

        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);
    }

    private void loadDummyData() {
        productList.add(new Product("Longi Solar Panel 550W", "High efficiency Monocrystalline Perc.", "PKR 22,500", android.R.drawable.ic_menu_gallery));
        productList.add(new Product("Inverex Inverter 3kW", "Hybrid Inverter with Wifi support.", "PKR 145,000", android.R.drawable.ic_menu_gallery));
        productList.add(new Product("Phoenix Battery 200Ah", "Deep Cycle Lead Acid Battery.", "PKR 45,000", android.R.drawable.ic_menu_gallery));
        productList.add(new Product("Solar Stand L2", "Galvanized Iron stand for 2 panels.", "PKR 8,500", android.R.drawable.ic_menu_gallery));
        productList.add(new Product("DC Wire 6mm", "Pure Copper high quality wire (per yard).", "PKR 450", android.R.drawable.ic_menu_gallery));
    }

    // --- INNER ADAPTER CLASS ---
    class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
        private List<Product> list;

        public ProductAdapter(List<Product> list) { this.list = list; }

        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
            return new ProductViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            // 1. Get the Product for this row (THIS DEFINES 'p')
            Product p = list.get(position);

            holder.name.setText(p.getName());
            holder.desc.setText(p.getDescription());
            holder.price.setText(p.getPrice());
            holder.img.setImageResource(p.getImageResId());

            // 2. Buy Button Logic (Save Order to Firestore)
            // 2. Buy Button Logic (Save Order to Firestore)
            holder.btnBuy.setOnClickListener(v -> {
                // 1. Get the actual email from SharedPreferences
                android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                String userEmail = prefs.getString("email", null);

                if (userEmail == null) {
                    Toast.makeText(ShopActivity.this, "Please log in again", Toast.LENGTH_SHORT).show();
                    return;
                }

                java.util.Map<String, Object> order = new java.util.HashMap<>();
                order.put("serviceType", "ORDER: " + p.getName());

                String today = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(new java.util.Date());
                order.put("date", today);
                order.put("status", "Pending");
                order.put("address", "Delivery to Home"); // You can change this later to ask for address
                order.put("email", userEmail); // FIXED: Using the real email now!
                order.put("notes", "Product Order from Shop"); // Added to match our ServiceRequest model

                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("service_requests")
                        .add(order)
                        .addOnSuccessListener(ref ->
                                Toast.makeText(ShopActivity.this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show()
                        )
                        .addOnFailureListener(e ->
                                Toast.makeText(ShopActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            });

            // 3. Item Click Logic (Open Product Details)
            // This is where 'p' is used to pass data to the next screen
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(ShopActivity.this, ProductDetailActivity.class);
                intent.putExtra("name", p.getName());
                intent.putExtra("price", p.getPrice());
                intent.putExtra("desc", p.getDescription());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ProductViewHolder extends RecyclerView.ViewHolder {
            TextView name, desc, price;
            ImageView img;
            Button btnBuy;

            public ProductViewHolder(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.tvProductName);
                desc = itemView.findViewById(R.id.tvProductDesc);
                price = itemView.findViewById(R.id.tvProductPrice);
                img = itemView.findViewById(R.id.imgProduct);
                btnBuy = itemView.findViewById(R.id.btnBuy);
            }
        }
    }
}