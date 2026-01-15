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

public class UserApprovalActivity extends AppCompatActivity {

    private ListView userListView;
    private FirebaseFirestore db;
    private ArrayList<User> pendingUserList;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_approval); // Point to renamed XML

        db = FirebaseFirestore.getInstance();
        pendingUserList = new ArrayList<>();
        userListView = findViewById(R.id.userListView);

        adapter = new UserAdapter();
        userListView.setAdapter(adapter);

        fetchUnapprovedUsers();
    }

    private void fetchUnapprovedUsers() {
        db.collection("pending_users")
                .whereNotEqualTo("status", "approved")
                .get()
                .addOnSuccessListener(snap -> {
                    pendingUserList.clear();
                    for (DocumentSnapshot doc : snap) {
                        pendingUserList.add(new User(doc.getId(),
                                doc.getString("firstName") + " " + doc.getString("lastName"),
                                doc.getString("email")));
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    class UserAdapter extends BaseAdapter {
        @Override public int getCount() { return pendingUserList.size(); }
        @Override public Object getItem(int i) { return pendingUserList.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(UserApprovalActivity.this).inflate(R.layout.item_user_approval, parent, false);
            }

            User user = pendingUserList.get(position);
            ((TextView)convertView.findViewById(R.id.tvName)).setText(user.name);
            ((TextView)convertView.findViewById(R.id.tvEmail)).setText(user.email);

            convertView.findViewById(R.id.btnApprove).setOnClickListener(v -> {
                db.collection("pending_users").document(user.id).update("status", "approved")
                        .addOnSuccessListener(aVoid -> {
                            pendingUserList.remove(position);
                            notifyDataSetChanged();
                            new GMailSender().sendEmail(UserApprovalActivity.this, user.email, "Approved!", "Welcome to Smart Solar!");
                        });
            });

            convertView.findViewById(R.id.btnReject).setOnClickListener(v -> {
                db.collection("pending_users").document(user.id).delete().addOnSuccessListener(aVoid -> {
                    pendingUserList.remove(position);
                    notifyDataSetChanged();
                });
            });

            return convertView;
        }
    }

    class User {
        String id, name, email;
        public User(String id, String name, String email) { this.id = id; this.name = name; this.email = email; }
    }
}