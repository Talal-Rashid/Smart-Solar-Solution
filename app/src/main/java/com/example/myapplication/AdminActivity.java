package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;
import java.util.ArrayList;
import android.content.Intent;

public class AdminActivity extends AppCompatActivity {

    private ListView userListView;
    private FirebaseFirestore db;
    private ArrayList<User> pendingUserList; // Custom Model List
    private UserAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 1. Initialize the new "Manage Orders" Button
        Button btnOrders = findViewById(R.id.btnViewOrders);
        btnOrders.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, AdminOrderActivity.class));
        });

        userListView = findViewById(R.id.userListView);
        db = FirebaseFirestore.getInstance();
        pendingUserList = new ArrayList<>();

        // Initialize Custom Adapter
        adapter = new UserAdapter();
        userListView.setAdapter(adapter);

        // Fetch ONLY pending users
        fetchUnapprovedUsers();
    }

    private void fetchUnapprovedUsers() {
        // FILTER: Only get users where status is NOT "approved"
        db.collection("pending_users")
                .whereNotEqualTo("status", "approved")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    pendingUserList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String id = doc.getId();
                        String email = doc.getString("email");
                        String name = doc.getString("firstName") + " " + doc.getString("lastName");

                        // Add to our list object
                        pendingUserList.add(new User(id, name, email));
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show());
    }

    // --- INNER CLASS: Custom Adapter to handle Buttons ---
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
                convertView = LayoutInflater.from(AdminActivity.this).inflate(R.layout.item_user_approval, parent, false);
            }

            // Get current user data
            User currentUser = pendingUserList.get(position);

            TextView tvName = convertView.findViewById(R.id.tvName);
            TextView tvEmail = convertView.findViewById(R.id.tvEmail);
            Button btnApprove = convertView.findViewById(R.id.btnApprove);
            Button btnReject = convertView.findViewById(R.id.btnReject);

            tvName.setText(currentUser.name);
            tvEmail.setText(currentUser.email);

            // --- APPROVE LOGIC ---
            btnApprove.setOnClickListener(v -> {
                db.collection("pending_users").document(currentUser.id)
                        .update("status", "approved")
                        .addOnSuccessListener(aVoid -> {
                            // 1. Remove from list visually
                            pendingUserList.remove(position);
                            notifyDataSetChanged();

                            // 2. Send Approval Email
                            GMailSender mailer = new GMailSender();
                            String subject = "Account Approved - Smart Solar Solution";
                            String body = "Hello " + currentUser.name + ",\n\nYour account has been approved! You can now login using your Email and PIN.\n\nWelcome aboard!";
                            mailer.sendEmail(AdminActivity.this, currentUser.email, subject, body);
                        });
            });

            // --- REJECT LOGIC ---
            btnReject.setOnClickListener(v -> {
                // Option A: Delete the document completely
                db.collection("pending_users").document(currentUser.id)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            pendingUserList.remove(position);
                            notifyDataSetChanged();
                            Toast.makeText(AdminActivity.this, "User Rejected", Toast.LENGTH_SHORT).show();
                        });
            });

            return convertView;
        }
    }

    // --- INNER CLASS: Simple User Model ---
    class User {
        String id, name, email;
        public User(String id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }
    }
}