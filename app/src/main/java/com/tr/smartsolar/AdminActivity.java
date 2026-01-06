package com.tr.smartsolar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;
import java.util.ArrayList;
import android.content.Intent;

public class AdminActivity extends AppCompatActivity {

    private ListView userListView;
    private FirebaseFirestore db;
    private ArrayList<User> pendingUserList;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force Light Mode for consistent Glassmorphism look
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();
        pendingUserList = new ArrayList<>();
        userListView = findViewById(R.id.userListView);

        // 1. Manage Orders Button - Glassmorphism Style
        Button btnOrders = findViewById(R.id.btnViewOrders);
        btnOrders.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, AdminOrderActivity.class));
        });

        // Initialize Custom Adapter
        adapter = new UserAdapter();
        userListView.setAdapter(adapter);

        fetchUnapprovedUsers();
    }

    private void fetchUnapprovedUsers() {
        db.collection("pending_users")
                .whereNotEqualTo("status", "approved")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    pendingUserList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String id = doc.getId();
                        String email = doc.getString("email");
                        String name = doc.getString("firstName") + " " + doc.getString("lastName");
                        pendingUserList.add(new User(id, name, email));
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error syncing data", Toast.LENGTH_SHORT).show());
    }

    class UserAdapter extends BaseAdapter {
        @Override
        public int getCount() { return pendingUserList.size(); }
        @Override
        public Object getItem(int position) { return pendingUserList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                // Inflate the modernized glass-item layout
                convertView = LayoutInflater.from(AdminActivity.this).inflate(R.layout.item_user_approval, parent, false);
            }

            User currentUser = pendingUserList.get(position);

            TextView tvName = convertView.findViewById(R.id.tvName);
            TextView tvEmail = convertView.findViewById(R.id.tvEmail);
            // Note: Changed to ImageButton to match the modernized UI layout
            ImageButton btnApprove = convertView.findViewById(R.id.btnApprove);
            ImageButton btnReject = convertView.findViewById(R.id.btnReject);

            tvName.setText(currentUser.name);
            tvEmail.setText(currentUser.email);

            // --- HEART ANIMATION: Staggered Fly-in ---
            animateItem(convertView, position);

            // APPROVE
            btnApprove.setOnClickListener(v -> {
                db.collection("pending_users").document(currentUser.id)
                        .update("status", "approved")
                        .addOnSuccessListener(aVoid -> {
                            pendingUserList.remove(position);
                            notifyDataSetChanged();

                            GMailSender mailer = new GMailSender();
                            String subject = "Solar Account Approved!";
                            String body = "Hello " + currentUser.name + ",\n\nWelcome to Smart Solar! Your account is active.";
                            mailer.sendEmail(AdminActivity.this, currentUser.email, subject, body);
                        });
            });

            // REJECT
            btnReject.setOnClickListener(v -> {
                db.collection("pending_users").document(currentUser.id)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            pendingUserList.remove(position);
                            notifyDataSetChanged();
                            Toast.makeText(AdminActivity.this, "Access Denied", Toast.LENGTH_SHORT).show();
                        });
            });

            return convertView;
        }

        private void animateItem(View view, int position) {
            view.setTranslationX(100f);
            view.setAlpha(0f);
            view.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(500)
                    .setStartDelay(position * 100L) // Each item follows the previous one
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    class User {
        String id, name, email;
        public User(String id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }
    }
}