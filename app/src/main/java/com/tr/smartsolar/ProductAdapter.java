package com.tr.smartsolar;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> list;
    private OnProductClickListener buyListener;

    public interface OnProductClickListener {
        void onBuyClick(Product product);
    }

    public ProductAdapter(List<Product> list, OnProductClickListener buyListener) {
        this.list = list;
        this.buyListener = buyListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = list.get(position);
        Context context = holder.itemView.getContext();

        holder.name.setText(p.getName());
        holder.price.setText("PKR " + String.format("%.0f", p.getPrice()));
        holder.desc.setText(p.getDescription());

        // 1. Fetch Ratings
        fetchRating(p.getName(), holder.ratingBar);

        // 2. Load Image
        Glide.with(context).load(p.getImageUrl()).placeholder(android.R.drawable.ic_menu_gallery).into(holder.img);

        // 3. Stock Management Logic
        if (p.getStockCount() <= 0) {
            holder.btnBuy.setEnabled(false);
            holder.btnBuy.setText("OUT OF STOCK");
            holder.btnBuy.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
        } else {
            holder.btnBuy.setEnabled(true);
            holder.btnBuy.setText("BUY NOW");
            holder.btnBuy.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F5A327")));
        }

        holder.btnBuy.setOnClickListener(v -> {
            if (buyListener != null) buyListener.onBuyClick(p);
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("name", p.getName());
            context.startActivity(intent);
        });
    }

    private void fetchRating(String name, RatingBar bar) {
        FirebaseFirestore.getInstance().collection("reviews").whereEqualTo("targetName", name)
                .get().addOnSuccessListener(snap -> {
                    float total = 0;
                    if (!snap.isEmpty()) {
                        for (var doc : snap) {
                            Double r = doc.getDouble("rating");
                            if (r != null) total += r.floatValue();
                        }
                        bar.setRating(total / snap.size());
                    } else { bar.setRating(0f); }
                });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView name, desc, price;
        ImageView img;
        Button btnBuy;
        RatingBar ratingBar;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvProductName);
            desc = itemView.findViewById(R.id.tvProductDesc);
            price = itemView.findViewById(R.id.tvProductPrice);
            img = itemView.findViewById(R.id.imgProduct);
            btnBuy = itemView.findViewById(R.id.btnBuy);
            ratingBar = itemView.findViewById(R.id.gridRatingBar);
        }
    }
}