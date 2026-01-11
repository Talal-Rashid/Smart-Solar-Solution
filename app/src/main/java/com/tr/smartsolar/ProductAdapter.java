package com.tr.smartsolar;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> list;

    public ProductAdapter(List<Product> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        // Inside onBindViewHolder of ProductAdapter.java
        Product p = list.get(position);
        Context context = holder.itemView.getContext();
        holder.name.setText(p.getName());

// Convert double to String for display and add the currency prefix
        holder.price.setText("PKR " + String.valueOf(p.getPrice()));

        holder.desc.setText(p.getDescription());

        // Glide with error handling
        Glide.with(context)
                .load(p.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(holder.img);

        // Hide Buy button in Vendor Panel
        if (context instanceof VendorActivity) {
            holder.btnBuy.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("name", p.getName());
            intent.putExtra("price", p.getPrice());
            intent.putExtra("desc", p.getDescription());
            intent.putExtra("imageUrl", p.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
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