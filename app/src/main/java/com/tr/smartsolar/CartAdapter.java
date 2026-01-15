package com.tr.smartsolar;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
    private List<CartItem> list;
    private OnItemRemovedListener listener;

    public interface OnItemRemovedListener {
        void onRemove(String itemId);
    }

    public CartAdapter(List<CartItem> list, OnItemRemovedListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = list.get(position);
        holder.name.setText(item.getProductName());
        holder.price.setText("PKR " + String.format("%,.0f", item.getPrice()));

        // Logic for Category Badges
        String cat = item.getCategory() != null ? item.getCategory() : "Product";
        holder.badge.setText(cat.toUpperCase());

        if (cat.equals("Service")) {
            holder.badge.setTextColor(Color.parseColor("#4CAF50")); // Green for Services
            holder.img.setImageResource(android.R.drawable.ic_menu_agenda);
        } else if (cat.equals("CustomSystem")) {
            holder.badge.setTextColor(Color.parseColor("#F5A327")); // Orange for Systems
            holder.img.setImageResource(android.R.drawable.ic_menu_manage);
        } else {
            holder.badge.setTextColor(Color.LTGRAY);
            Glide.with(holder.itemView.getContext()).load(item.getImageUrl()).into(holder.img);
        }

        holder.btnRemove.setOnClickListener(v -> listener.onRemove(item.getId()));
    }

    @Override
    public int getItemCount() { return list.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, badge;
        ImageView img, btnRemove;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvCartItemName);
            price = itemView.findViewById(R.id.tvCartItemPrice);
            badge = itemView.findViewById(R.id.tvCartItemCategory);
            img = itemView.findViewById(R.id.imgCartItem);
            btnRemove = itemView.findViewById(R.id.btnRemoveItem);
        }
    }
}